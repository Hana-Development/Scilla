package org.hanayori.scilla.world;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.generator.WorldInfo;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.noise.SimplexOctaveGenerator;
import org.hanayori.scilla.config.impl.WorldConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.lang.reflect.Proxy;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WorldGeneratorTest {

    @Test
    void parsesBiomeKeysWithAndWithoutNamespace() {
        assertEquals(NamespacedKey.minecraft("plains"), ScillaBiomeProvider.parseBiomeKey("plains"));
        assertEquals(NamespacedKey.minecraft("plains"), ScillaBiomeProvider.parseBiomeKey("  PLAINS  "));
        assertEquals(NamespacedKey.minecraft("nether_wastes"), ScillaBiomeProvider.parseBiomeKey("minecraft:nether_wastes"));
        assertNull(ScillaBiomeProvider.parseBiomeKey(""));
        assertNull(ScillaBiomeProvider.parseBiomeKey("   "));
        assertNull(ScillaBiomeProvider.parseBiomeKey(null));
    }

    @Test
    void replacementsPickConfiguredBiomes() {
        SimplexOctaveGenerator patchNoise = CenterArea.createNoise(42L, 2, 0.004);
        assertEquals("forest", ScillaBiomeProvider.pickTarget(101, 0, "ocean", List.of("forest"), patchNoise));
        assertEquals("desert", ScillaBiomeProvider.pickTarget(-200, 50, "desert", null, patchNoise));

        // Multi-biome replacement splits large oceans into multiple configured biomes
        List<String> targets = ScillaBiomeProvider.resolveTargets("plains, forest, birch_forest", "deep_ocean", s -> s);
        assertEquals(List.of("plains", "forest", "birch_forest"), targets);
        java.util.Set<String> observed = new java.util.HashSet<>();
        for (int x = 200; x <= 1200; x += 100) {
            observed.add(ScillaBiomeProvider.pickTarget(x, 300, "deep_ocean", targets, patchNoise));
        }
        assertTrue(observed.size() >= 2);

        // Environment filtering excludes custom/other dimensions
        assertTrue(ScillaBiomeProvider.isOverworldBiome("plains"));
        assertFalse(ScillaBiomeProvider.isOverworldBiome("nether_wastes"));
        assertFalse(ScillaBiomeProvider.isOverworldBiome("the_end"));
        assertFalse(ScillaBiomeProvider.isOverworldBiome("custom"));
    }

    @Test
    void centerBiomeIsPickedOncePerWorld() {
        List<String> biomes = ScillaBiomeProvider.resolveTargets("plains, desert, savanna", null, s -> s);
        java.util.Set<String> observed = new java.util.HashSet<>();
        for (long seed = 0; seed < 100; seed++) {
            String picked = ScillaBiomeProvider.pickCenter(seed, biomes);
            assertEquals(picked, ScillaBiomeProvider.pickCenter(seed, biomes));
            observed.add(picked);
        }
        assertEquals(java.util.Set.copyOf(biomes), observed);

        // A single biome still works
        assertEquals("plains", ScillaBiomeProvider.pickCenter(
                42L, ScillaBiomeProvider.resolveTargets("plains", null, s -> s)));
    }

    @Test
    void returnsNullProviderWhenDisabledOrNothingConfigured() {
        WorldConfig.WorldGeneratorConfig disabled = WorldConfig.WorldGeneratorConfig.defaultOverworld();
        disabled.setEnabled(false);
        assertNull(ScillaBiomeProvider.fromConfig(disabled, key -> null));

        WorldConfig.WorldGeneratorConfig empty = new WorldConfig.WorldGeneratorConfig();
        empty.setEnabled(true);
        empty.setCenterBiome(new WorldConfig.CenterBiome(false, 100, "plains", false, false, false, false));
        empty.setBiomeReplacement(new WorldConfig.BiomeReplacement(false, Map.of()));
        assertNull(ScillaBiomeProvider.fromConfig(empty, key -> null));
    }

    @Test
    void oceanTerrainReplacerDetectsRangeBiomeKeysAndSmoothElevation() {
        CenterArea area = new CenterArea(100 - CenterArea.EDGE_BUFFER); // reaches 100 with the buffer
        assertTrue(area.mayTouchChunk(0, 0));
        assertTrue(area.mayTouchChunk(6, 0)); // x = 96..111
        assertFalse(area.mayTouchChunk(7, 0)); // x = 112..127
        assertTrue(area.mayTouchChunk(-7, 0)); // x = -112..-97
        assertFalse(area.mayTouchChunk(-8, 0)); // x = -128..-113

        assertTrue(OceanTerrainReplacer.isAquaticBiomeKey("ocean"));
        assertTrue(OceanTerrainReplacer.isAquaticBiomeKey("minecraft:deep_frozen_ocean"));
        assertTrue(OceanTerrainReplacer.isAquaticBiomeKey("river"));
        assertFalse(OceanTerrainReplacer.isAquaticBiomeKey("plains"));

        SimplexOctaveGenerator noise = new SimplexOctaveGenerator(12345L, 4);
        noise.setScale(0.01);

        // Shallow coastlines stay flush at sea level + 1
        assertEquals(0, OceanTerrainReplacer.computeExtraElevation(noise, 50, 50, 1));
        // Deep ocean elevation stays in gentle [0..5] range
        int deepElevation = OceanTerrainReplacer.computeExtraElevation(noise, 250, -180, 25);
        assertTrue(deepElevation >= 0 && deepElevation <= 5);
    }

    @Test
    void drainsCaveWaterInsideCenterRangeAndKeepsLava() {
        Map<List<Object>, Material> blocks = new HashMap<>(Map.of(
                List.of(3, -20, 5), Material.WATER,
                List.of(3, -21, 5), Material.LAVA));
        ChunkGenerator.ChunkData chunk = (ChunkGenerator.ChunkData) Proxy.newProxyInstance(
                WorldGeneratorTest.class.getClassLoader(),
                new Class<?>[] {ChunkGenerator.ChunkData.class},
                (self, method, args) -> switch (method.getName()) {
                    case "getMinHeight" -> -64;
                    case "getType" -> blocks.getOrDefault(List.of(args), Material.STONE);
                    case "setBlock" -> {
                        blocks.put(List.of(args[0], args[1], args[2]), (Material) args[3]);
                        yield null;
                    }
                    default -> throw new UnsupportedOperationException(method.getName());
                });

        OceanTerrainReplacer replacer = new OceanTerrainReplacer(true, 100, false, null);
        replacer.drainWater(42L, 8, 0, chunk); // x = 131, past the edge buffer
        assertEquals(Material.WATER, blocks.get(List.of(3, -20, 5)));

        replacer.drainWater(42L, 6, 0, chunk); // x = 99, inside the range
        assertEquals(Material.CAVE_AIR, blocks.get(List.of(3, -20, 5)));
        assertEquals(Material.LAVA, blocks.get(List.of(3, -21, 5)));
    }

    @Test
    void centerAreaCoversRangeWithUnevenEdgeInsideBuffer() {
        CenterArea area = new CenterArea(100);
        java.util.Set<Integer> edges = new java.util.HashSet<>();
        for (int z = -100; z <= 100; z++) {
            assertTrue(area.contains(42L, 100, z));
            assertTrue(area.contains(42L, -101, z));
            assertFalse(area.contains(42L, 131, z));
            int edge = 101;
            while (area.contains(42L, edge + 1, z)) {
                edge++;
            }
            edges.add(edge);
        }
        assertTrue(edges.size() >= 8, "edge is too straight: " + edges);
        assertTrue(area.mayTouchChunk(8, 0)); // x = 128..143
        assertFalse(area.mayTouchChunk(9, 0)); // x = 144..159
    }

    @Test
    void keepsFilledLandLevelWithStructures() {
        assertEquals(OceanTerrainReplacer.SEA_LEVEL, fillOcean(new BoundingBox(-20, 51, -20, 40, 90, 40)));
        assertTrue(fillOcean(new BoundingBox(-20, 10, -20, 40, 50, 40)) > OceanTerrainReplacer.SEA_LEVEL); // underground
        assertTrue(fillOcean(new BoundingBox(200, 51, 200, 240, 90, 240)) > OceanTerrainReplacer.SEA_LEVEL); // far away
    }

    @Test
    void remembersStructuresAfterRestart(@TempDir Path dir) {
        Path file = dir.resolve("structures.txt");
        OceanTerrainReplacer before = new OceanTerrainReplacer(true, 100, false, null);
        before.loadStructures(file);
        before.addStructure(new BoundingBox(-20, 51, -20, 40, 90, 40));

        OceanTerrainReplacer after = new OceanTerrainReplacer(true, 100, false, null);
        assertTrue(fillOcean(after) > OceanTerrainReplacer.SEA_LEVEL);
        after.loadStructures(file);
        assertEquals(OceanTerrainReplacer.SEA_LEVEL, fillOcean(after));
    }

    private static int fillOcean(BoundingBox structure) {
        OceanTerrainReplacer replacer = new OceanTerrainReplacer(true, 100, false, null);
        replacer.addStructure(structure);
        return fillOcean(replacer);
    }

    /** Fills a chunk of 20 blocks deep water and returns its highest land block. */
    private static int fillOcean(OceanTerrainReplacer replacer) {
        int[] top = {0};
        ChunkGenerator.ChunkData chunk = (ChunkGenerator.ChunkData) Proxy.newProxyInstance(
                WorldGeneratorTest.class.getClassLoader(),
                new Class<?>[] {ChunkGenerator.ChunkData.class},
                (self, method, args) -> switch (method.getName()) {
                    case "getMinHeight" -> -64;
                    case "getMaxHeight" -> 320;
                    case "getType" -> (int) args[1] > 62 ? Material.AIR : (int) args[1] > 42 ? Material.WATER : Material.STONE;
                    case "setRegion" -> {
                        top[0] = Math.max(top[0], (int) args[4] - 1);
                        yield null;
                    }
                    default -> throw new UnsupportedOperationException(method.getName());
                });
        WorldInfo worldInfo = (WorldInfo) Proxy.newProxyInstance(
                WorldGeneratorTest.class.getClassLoader(), new Class<?>[] {WorldInfo.class}, (self, method, args) -> 42L);
        replacer.applyNoise(worldInfo, 0, 0, chunk);
        return top[0];
    }

    @Test
    void centerStructureSettingControlsStructuresInCenterOnly() {
        BoundingBox center = new BoundingBox(120, 60, 0, 160, 80, 40);
        BoundingBox outside = new BoundingBox(140, 60, 0, 180, 80, 40);
        WorldConfig.WorldGeneratorConfig config = WorldConfig.WorldGeneratorConfig.defaultOverworld();
        assertFalse(config.getCenterBiome().isStructure());

        ScillaChunkGenerator blocked = ScillaChunkGenerator.fromConfig(World.Environment.NORMAL, config, null);
        assertFalse(blocked.acceptStructure(center, false));
        assertTrue(blocked.acceptStructure(outside, false));

        config.getCenterBiome().setStructure(true);
        assertTrue(ScillaChunkGenerator.fromConfig(World.Environment.NORMAL, config, null).acceptStructure(center, false));
    }

    @Test
    void detectsAquaticBiomesUpToOneChunkAway() {
        assertTrue(OceanTerrainReplacer.isNearAquaticBiome(0, 0, (x, z) -> x < 0 ? "ocean" : "plains"));
        assertFalse(OceanTerrainReplacer.isNearAquaticBiome(1, 0, (x, z) -> x < 0 ? "ocean" : "plains"));
    }

    @Test
    void customOrePopulatorResolvesHostsAndStripTargetsForOverworld() {
        WorldConfig.OreConfig diamond = new WorldConfig.OreConfig(
                true, Material.DIAMOND_ORE, Material.DEEPSLATE_DIAMOND_ORE, true, -64, 16, 8, 5, 1.0);

        // Overworld hosts
        assertEquals(Material.DIAMOND_ORE, CustomOrePopulator.resolveReplacementForHost(Material.STONE, diamond));
        assertEquals(
                Material.DEEPSLATE_DIAMOND_ORE,
                CustomOrePopulator.resolveReplacementForHost(Material.DEEPSLATE, diamond));
        assertNull(CustomOrePopulator.resolveReplacementForHost(Material.DIRT, diamond));

        // Strip replacements
        assertEquals(Material.STONE, CustomOrePopulator.resolveStripReplacement(Material.DIAMOND_ORE, 10));
        assertEquals(
                Material.DEEPSLATE, CustomOrePopulator.resolveStripReplacement(Material.DEEPSLATE_DIAMOND_ORE, -30));

        CustomOrePopulator populator = new CustomOrePopulator(List.of(diamond));
        assertTrue(populator.getVanillaToStrip().contains(Material.DIAMOND_ORE));
        assertTrue(populator.getVanillaToStrip().contains(Material.DEEPSLATE_DIAMOND_ORE));
    }

    @Test
    void chunkGeneratorBuildsExpectedPopulatorsForOverworld() {
        WorldConfig.WorldGeneratorConfig overworld = WorldConfig.WorldGeneratorConfig.defaultOverworld();
        overworld.getCenterBiome().setDryLand(true);
        overworld.getOres().setEnabled(true);
        ScillaChunkGenerator overworldGen = ScillaChunkGenerator.fromConfig(World.Environment.NORMAL, overworld, null);
        assertNotNull(overworldGen);
        assertTrue(overworldGen.hasTerrainReplacer());
        assertEquals(1, overworldGen.getDefaultPopulators(null).size());
        assertTrue(overworldGen.getDefaultPopulators(null).getFirst() instanceof CustomOrePopulator);
        assertTrue(overworldGen.shouldGenerateNoise());
        assertTrue(overworldGen.shouldGenerateStructures());
    }

    @Test
    void worldConfigDefaultsIncludeOverworldOres() {
        WorldConfig config = new WorldConfig();
        assertTrue(config.getOverworld().isEnabled());
        assertTrue(config.getOverworld().getCenterBiome().isEnabled());
        assertEquals(100, config.getOverworld().getCenterBiome().getRange());
        assertTrue(config.getOverworld().getOres().getEntries().containsKey("diamond"));
    }
}
