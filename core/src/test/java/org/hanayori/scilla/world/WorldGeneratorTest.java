package org.hanayori.scilla.world;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.util.noise.SimplexOctaveGenerator;
import org.hanayori.scilla.config.impl.WorldConfig;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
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
    void centerBiomeOverridesInsideRangeAndReplacementsApplyOutside() {
        Map<String, List<String>> replacements = Map.of(
                "ocean", List.of("forest"),
                "deep_ocean", List.of("plains", "forest", "birch_forest"));
        SimplexOctaveGenerator patchNoise = new SimplexOctaveGenerator(42L, 2);
        patchNoise.setScale(0.004);

        // Inside [-100, 100] -> always plains
        assertTrue(ScillaBiomeProvider.isInCenterRange(0, 0, 100));
        assertTrue(ScillaBiomeProvider.isInCenterRange(100, -100, 100));
        assertEquals("plains", ScillaBiomeProvider.resolveMapped(0, 0, "ocean", "plains", 100, replacements, patchNoise));
        assertEquals("plains", ScillaBiomeProvider.resolveMapped(100, -100, "desert", "plains", 100, replacements, patchNoise));

        // Outside [-100, 100] -> replacements apply, others stay vanilla
        assertFalse(ScillaBiomeProvider.isInCenterRange(101, 0, 100));
        assertEquals("forest", ScillaBiomeProvider.resolveMapped(101, 0, "ocean", "plains", 100, replacements, patchNoise));
        assertEquals("desert", ScillaBiomeProvider.resolveMapped(-200, 50, "desert", "plains", 100, replacements, patchNoise));

        // Multi-biome replacement splits large oceans into multiple configured biomes
        List<String> targets = ScillaBiomeProvider.resolveTargets("plains, forest, birch_forest", "deep_ocean", s -> s);
        assertEquals(List.of("plains", "forest", "birch_forest"), targets);
        java.util.Set<String> observed = new java.util.HashSet<>();
        for (int x = 200; x <= 1200; x += 100) {
            observed.add(ScillaBiomeProvider.resolveMapped(x, 300, "deep_ocean", "plains", 100, replacements, patchNoise));
        }
        assertTrue(observed.size() >= 2);

        // Center disabled (null) -> replacements still apply at 0,0
        assertEquals("forest", ScillaBiomeProvider.resolveMapped(0, 0, "ocean", null, 100, replacements, patchNoise));

        // Environment filtering excludes custom/other dimensions
        assertTrue(ScillaBiomeProvider.isOverworldBiome("plains"));
        assertFalse(ScillaBiomeProvider.isOverworldBiome("nether_wastes"));
        assertFalse(ScillaBiomeProvider.isOverworldBiome("the_end"));
        assertFalse(ScillaBiomeProvider.isOverworldBiome("custom"));
    }

    @Test
    void returnsNullProviderWhenDisabledOrNothingConfigured() {
        WorldConfig.WorldGeneratorConfig disabled = WorldConfig.WorldGeneratorConfig.defaultOverworld();
        disabled.setEnabled(false);
        assertNull(ScillaBiomeProvider.fromConfig(disabled, key -> null));

        WorldConfig.WorldGeneratorConfig empty = new WorldConfig.WorldGeneratorConfig();
        empty.setEnabled(true);
        empty.setCenterBiome(new WorldConfig.CenterBiome(false, 100, "plains", false));
        empty.setBiomeReplacement(new WorldConfig.BiomeReplacement(false, Map.of()));
        assertNull(ScillaBiomeProvider.fromConfig(empty, key -> null));
    }

    @Test
    void oceanTerrainReplacerDetectsRangeBiomeKeysAndSmoothElevation() {
        assertTrue(OceanTerrainReplacer.isChunkInRange(0, 0, 100));
        assertTrue(OceanTerrainReplacer.isChunkInRange(6, 0, 100)); // x = 96..111
        assertFalse(OceanTerrainReplacer.isChunkInRange(7, 0, 100)); // x = 112..127
        assertTrue(OceanTerrainReplacer.isChunkInRange(-7, 0, 100)); // x = -112..-97
        assertFalse(OceanTerrainReplacer.isChunkInRange(-8, 0, 100)); // x = -128..-113

        assertTrue(OceanTerrainReplacer.isAquaticBiomeKey("ocean"));
        assertTrue(OceanTerrainReplacer.isAquaticBiomeKey("minecraft:deep_frozen_ocean"));
        assertTrue(OceanTerrainReplacer.isAquaticBiomeKey("river"));
        assertFalse(OceanTerrainReplacer.isAquaticBiomeKey("plains"));

        SimplexOctaveGenerator noise = new SimplexOctaveGenerator(12345L, 4);
        noise.setScale(0.01);

        // Shallow coastlines stay flush at sea level + 1
        assertEquals(0, OceanTerrainReplacer.computeExtraElevation(noise, 50, 50, 1, false));
        // Deep ocean elevation stays in gentle [0..5] range (or [0..4] at center)
        int deepElevation = OceanTerrainReplacer.computeExtraElevation(noise, 250, -180, 25, false);
        assertTrue(deepElevation >= 0 && deepElevation <= 5);
        int centerElevation = OceanTerrainReplacer.computeExtraElevation(noise, 40, -30, 25, true);
        assertTrue(centerElevation >= 0 && centerElevation <= 4);
    }

    @Test
    void drainsCaveWaterInsideCenterRangeAndKeepsLava() {
        Map<List<Object>, Material> blocks = new HashMap<>(Map.of(
                List.of(3, -20, 5), Material.WATER, // x = 99, inside the range
                List.of(3, -21, 5), Material.LAVA,
                List.of(5, -20, 5), Material.WATER)); // x = 101, outside the range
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

        new OceanTerrainReplacer(true, 100, false, null).drainWater(6, 0, chunk);

        assertEquals(Map.of(
                List.of(3, -20, 5), Material.CAVE_AIR,
                List.of(3, -21, 5), Material.LAVA,
                List.of(5, -20, 5), Material.WATER), blocks);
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
