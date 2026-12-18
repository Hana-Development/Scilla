package org.hanayori.scilla.world;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Biome;
import org.bukkit.generator.BiomeProvider;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.generator.WorldInfo;
import org.bukkit.util.noise.SimplexOctaveGenerator;

import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;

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
    private final boolean replaceAllSurfaceWater;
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
        BiomeProvider vanilla = worldInfo.vanillaBiomeProvider();
        if (isNearAquaticBiome(chunkX, chunkZ,
                (x, z) -> vanilla.getBiome(worldInfo, x, SEA_LEVEL, z).getKey().getKey())) {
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
