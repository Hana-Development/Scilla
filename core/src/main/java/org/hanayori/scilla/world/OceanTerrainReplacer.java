package org.hanayori.scilla.world;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Biome;
import org.bukkit.generator.BiomeProvider;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.generator.WorldInfo;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.noise.SimplexOctaveGenerator;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;

@Slf4j
public class OceanTerrainReplacer {

    static final int SEA_LEVEL = 62;

    private static final Set<String> AQUATIC_BIOME_KEYS = Set.of(
            "ocean",
            "deep_ocean",
            "cold_ocean",
            "deep_cold_ocean",
            "lukewarm_ocean",
            "deep_lukewarm_ocean",
            "warm_ocean",
            "frozen_ocean",
            "deep_frozen_ocean",
            "river",
            "frozen_river");

    private final boolean centerDryLand;
    private final CenterArea centerArea;
    @Getter
    private final boolean replaceAllSurfaceWater;
    private final Set<BoundingBox> surfaceStructures = ConcurrentHashMap.newKeySet();
    private Path structureFile;
    private final Map<Long, SimplexOctaveGenerator> noiseCache = new ConcurrentHashMap<>();

    public OceanTerrainReplacer(
            boolean centerDryLand,
            int centerRange,
            boolean replaceBiomeTerrain,
            Map<Biome, List<Biome>> replacements) {
        this.centerDryLand = centerDryLand;
        this.centerArea = new CenterArea(centerRange);
        Map<Biome, List<Biome>> map = replacements == null ? Collections.emptyMap() : replacements;
        this.replaceAllSurfaceWater = replaceBiomeTerrain && hasAquaticToLandReplacement(map);
    }

    private static boolean hasAquaticToLandReplacement(Map<Biome, List<Biome>> replacements) {
        for (Map.Entry<Biome, List<Biome>> entry : replacements.entrySet()) {
            String src = entry.getKey().getKey().getKey();
            if (!isAquaticBiomeKey(src)) {
                continue;
            }
            for (Biome target : entry.getValue()) {
                if (!isAquaticBiomeKey(target.getKey().getKey())) {
                    return true;
                }
            }
        }
        return false;
    }

    static boolean isAquaticBiomeKey(String biomeKey) {
        if (biomeKey == null || biomeKey.isBlank()) {
            return false;
        }
        NamespacedKey parsed = NamespacedKey.fromString(biomeKey.trim().toLowerCase(Locale.ROOT));
        return parsed != null && AQUATIC_BIOME_KEYS.contains(parsed.getKey());
    }

    static boolean isAir(Material material) {
        return material == Material.AIR || material == Material.CAVE_AIR || material == Material.VOID_AIR;
    }

    static int computeExtraElevation(
            SimplexOctaveGenerator noise, int x, int z, int waterDepth) {
        if (waterDepth <= 1) {
            return 0;
        }
        double sample = noise.noise(x, z, 0.5, 0.5, true); // [-1.0 .. 1.0]
        double normalized = Math.clamp((sample + 1.0) * 0.5, 0.0, 1.0);
        double depthFactor = Math.clamp((waterDepth - 1.0) / 10.0, 0.0, 1.0);
        return (int) Math.round(normalized * 5.0 * depthFactor);
    }

    /**
     * Vanilla places structures before the terrain exists, at the height of the original water surface.
     * Remember where they are so the filled land stays level with them.
     */
    public void addStructure(BoundingBox box) {
        // Underground structures don't reach this high, including the 12 blocks vanilla pads some boxes with
        if (box.getMaxY() > SEA_LEVEL + 3) {
            BoundingBox area = flatArea(box.getMinX(), box.getMinZ(), box.getMaxX(), box.getMaxZ());
            if (surfaceStructures.add(area)) {
                saveStructure(area);
            }
        }
    }

    // Structures only matter by their x and z here, so all areas share the same height
    private static BoundingBox flatArea(double minX, double minZ, double maxX, double maxZ) {
        return new BoundingBox(minX, -1, minZ, maxX, 1, maxZ);
    }

    /**
     * Loads the structures found before a restart and saves new ones to the same file. Vanilla doesn't
     * report a structure again after a restart, even if part of the terrain around it is still missing.
     */
    public synchronized void loadStructures(Path file) {
        structureFile = file;
        if (!Files.exists(file)) {
            return;
        }
        try {
            for (String line : Files.readAllLines(file)) {
                String[] parts = line.split(" ");
                if (parts.length == 4) {
                    surfaceStructures.add(flatArea(
                            Double.parseDouble(parts[0]),
                            Double.parseDouble(parts[1]),
                            Double.parseDouble(parts[2]),
                            Double.parseDouble(parts[3])));
                }
            }
        } catch (IOException | NumberFormatException e) {
            log.warn("Failed to load structures from {}: {}", file, e.getMessage());
        }
    }

    private synchronized void saveStructure(BoundingBox area) {
        if (structureFile == null) {
            return;
        }
        try {
            Files.writeString(
                    structureFile,
                    area.getMinX() + " " + area.getMinZ() + " " + area.getMaxX() + " " + area.getMaxZ() + "\n",
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND);
        } catch (IOException e) {
            log.warn("Failed to save a structure to {}: {}", structureFile, e.getMessage());
        }
    }

    static double distanceToStructure(int x, int z, List<BoundingBox> structures) {
        double distance = Double.MAX_VALUE;
        for (BoundingBox box : structures) {
            double distX = Math.max(0, Math.max(box.getMinX() - x, x - box.getMaxX()));
            double distZ = Math.max(0, Math.max(box.getMinZ() - z, z - box.getMaxZ()));
            distance = Math.min(distance, Math.hypot(distX, distZ));
        }
        return distance;
    }

    /** The surface structures within 32 blocks of a chunk. */
    List<BoundingBox> getStructuresNear(int chunkX, int chunkZ) {
        int baseX = chunkX << 4;
        int baseZ = chunkZ << 4;
        BoundingBox area = flatArea(baseX - 32, baseZ - 32, baseX + 48, baseZ + 48);
        return surfaceStructures.stream().filter(area::overlaps).toList();
    }

    /** How far the land may rise above sea level here: 0 at structures, then sloping up around them. */
    static int computeMaxRise(SimplexOctaveGenerator noise, int x, int z, List<BoundingBox> structures) {
        double distance = distanceToStructure(x, z, structures);
        // Vary the flat margin by 0 to 8 blocks so the slope doesn't follow the box in straight lines
        double margin = (noise.noise(x * 8.0, z * 8.0, 0.5, 0.5, true) + 1.0) * 4.0;
        return (int) Math.clamp((distance - margin) / 3.0, 0.0, 6.0);
    }

    private boolean affectsChunk(int chunkX, int chunkZ) {
        return replaceAllSurfaceWater || (centerDryLand && centerArea.mayTouchChunk(chunkX, chunkZ));
    }

    public void applyNoise(
            WorldInfo worldInfo, int chunkX, int chunkZ, ChunkGenerator.ChunkData chunkData) {
        if (!affectsChunk(chunkX, chunkZ)) {
            return;
        }

        int baseX = chunkX << 4;
        int baseZ = chunkZ << 4;
        int minY = Math.max(chunkData.getMinHeight(), 0);
        int maxY = chunkData.getMaxHeight() - 1;
        SimplexOctaveGenerator noise = getNoise(worldInfo.getSeed());
        // 32 blocks is past the end of the slope in computeMaxRise
        List<BoundingBox> structures = getStructuresNear(chunkX, chunkZ);

        for (int dx = 0; dx < 16; dx++) {
            int x = baseX + dx;
            for (int dz = 0; dz < 16; dz++) {
                int z = baseZ + dz;

                if (!replaceAllSurfaceWater && !centerArea.contains(worldInfo.getSeed(), x, z)) {
                    continue;
                }

                // Only fill open surface water at sea level (flooded caves are handled by drainCaves)
                if (chunkData.getType(dx, SEA_LEVEL, dz) != Material.WATER
                        || !isAir(chunkData.getType(dx, SEA_LEVEL + 1, dz))) {
                    continue;
                }

                int floorY = SEA_LEVEL;
                while (floorY >= minY) {
                    Material current = chunkData.getType(dx, floorY, dz);
                    if (current != Material.WATER && !isAir(current)) {
                        break;
                    }
                    floorY--;
                }

                int waterDepth = SEA_LEVEL - floorY;
                int rise = 1 + computeExtraElevation(noise, x, z, waterDepth);
                if (!structures.isEmpty()) {
                    rise = Math.min(rise, computeMaxRise(noise, x, z, structures));
                }

                int topY = Math.min(maxY, SEA_LEVEL + rise);
                chunkData.setRegion(dx, floorY + 1, dz, dx + 1, topY + 1, dz + 1, Material.STONE);
            }
        }
    }

    /**
     * Removes the water that vanilla puts in caves below an ocean. Must run after the vanilla carvers,
     * because they flood the caves they carve as well.
     */
    public void drainCaves(
            WorldInfo worldInfo, int chunkX, int chunkZ, ChunkGenerator.ChunkData chunkData) {
        if (!affectsChunk(chunkX, chunkZ)) {
            return;
        }
        if (isNearAquaticBiome(worldInfo, chunkX, chunkZ)) {
            drainWater(worldInfo.getSeed(), chunkX, chunkZ, chunkData);
        }
    }

    void drainWater(long seed, int chunkX, int chunkZ, ChunkGenerator.ChunkData chunkData) {
        int baseX = chunkX << 4;
        int baseZ = chunkZ << 4;
        int minY = chunkData.getMinHeight();

        for (int dx = 0; dx < 16; dx++) {
            for (int dz = 0; dz < 16; dz++) {
                if (!replaceAllSurfaceWater && !centerArea.contains(seed, baseX + dx, baseZ + dz)) {
                    continue;
                }
                for (int y = minY; y <= SEA_LEVEL; y++) {
                    if (chunkData.getType(dx, y, dz) == Material.WATER) {
                        chunkData.setBlock(dx, y, dz, Material.CAVE_AIR);
                    }
                }
            }
        }
    }

    static boolean isNearAquaticBiome(WorldInfo worldInfo, int chunkX, int chunkZ) {
        BiomeProvider vanilla = worldInfo.vanillaBiomeProvider();
        return isNearAquaticBiome(chunkX, chunkZ,
                (x, z) -> vanilla.getBiome(worldInfo, x, SEA_LEVEL, z).getKey().getKey());
    }

    // Vanilla decides cave flooding per 16-block cell, so ocean water reaches slightly past the coast.
    static boolean isNearAquaticBiome(
            int chunkX, int chunkZ, BiFunction<Integer, Integer, String> biomeKeyAt) {
        for (int dx = -16; dx <= 32; dx += 8) {
            for (int dz = -16; dz <= 32; dz += 8) {
                if (isAquaticBiomeKey(biomeKeyAt.apply((chunkX << 4) + dx, (chunkZ << 4) + dz))) {
                    return true;
                }
            }
        }
        return false;
    }

    private SimplexOctaveGenerator getNoise(long seed) {
        return noiseCache.computeIfAbsent(seed, s -> CenterArea.createNoise(s, 4, 0.01));
    }
}
