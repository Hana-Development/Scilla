package org.hanayori.scilla.manager.world;

import org.bukkit.Material;
import org.bukkit.block.Biome;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.generator.WorldInfo;
import org.bukkit.util.noise.SimplexOctaveGenerator;

import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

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
    private final int centerRange;
    private final boolean replaceAllSurfaceWater;
    private final Map<Long, SimplexOctaveGenerator> noiseCache = new ConcurrentHashMap<>();

    public OceanTerrainReplacer(
            boolean centerDryLand,
            int centerRange,
            boolean replaceBiomeTerrain,
            Map<Biome, List<Biome>> replacements) {
        this.centerDryLand = centerDryLand;
        this.centerRange = Math.max(0, centerRange);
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
        return AQUATIC_BIOME_KEYS.contains(normalizeKey(biomeKey));
    }

    private static String normalizeKey(String biomeKey) {
        String key = biomeKey == null ? "" : biomeKey.trim().toLowerCase(Locale.ROOT);
        if (key.startsWith("minecraft:")) {
            key = key.substring("minecraft:".length());
        }
        return key;
    }

    static boolean isChunkInRange(int chunkX, int chunkZ, int range) {
        int minX = chunkX << 4;
        int maxX = minX + 15;
        int minZ = chunkZ << 4;
        int maxZ = minZ + 15;
        return maxX >= -range && minX <= range && maxZ >= -range && minZ <= range;
    }

    static boolean isAir(Material material) {
        return material == Material.AIR || material == Material.CAVE_AIR || material == Material.VOID_AIR;
    }

    static int computeExtraElevation(
            SimplexOctaveGenerator noise, int x, int z, int waterDepth, boolean isCenter) {
        if (waterDepth <= 1) {
            return 0;
        }
        double sample = noise.noise(x, z, 0.5, 0.5, true); // [-1.0 .. 1.0]
        double normalized = Math.clamp((sample + 1.0) * 0.5, 0.0, 1.0);
        double depthFactor = Math.clamp((waterDepth - 1.0) / 10.0, 0.0, 1.0);
        double maxHills = isCenter ? 4.0 : 5.0;
        return (int) Math.round(normalized * maxHills * depthFactor);
    }

    public void applyNoise(
            WorldInfo worldInfo, int chunkX, int chunkZ, ChunkGenerator.ChunkData chunkData) {
        boolean chunkInCenter = centerDryLand && isChunkInRange(chunkX, chunkZ, centerRange);
        if (!chunkInCenter && !replaceAllSurfaceWater) {
            return;
        }

        int baseX = chunkX << 4;
        int baseZ = chunkZ << 4;
        int minY = Math.max(chunkData.getMinHeight(), 0);
        int maxY = chunkData.getMaxHeight() - 1;
        SimplexOctaveGenerator noise = null;

        for (int dx = 0; dx < 16; dx++) {
            int x = baseX + dx;
            for (int dz = 0; dz < 16; dz++) {
                int z = baseZ + dz;

                boolean inCenter = chunkInCenter && Math.abs(x) <= centerRange && Math.abs(z) <= centerRange;
                if (!replaceAllSurfaceWater && !inCenter) {
                    continue;
                }

                // Only fill open surface water at sea level (leave underground flooded caves intact)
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
                int extra = 0;
                if (waterDepth > 1) {
                    if (noise == null) {
                        noise = getNoise(worldInfo.getSeed());
                    }
                    extra = computeExtraElevation(noise, x, z, waterDepth, inCenter);
                }

                int topY = Math.min(maxY, SEA_LEVEL + 1 + extra);
                chunkData.setRegion(dx, floorY + 1, dz, dx + 1, topY + 1, dz + 1, Material.STONE);
            }
        }
    }

    private SimplexOctaveGenerator getNoise(long seed) {
        return noiseCache.computeIfAbsent(seed, s -> {
            SimplexOctaveGenerator generator = new SimplexOctaveGenerator(s, 4);
            generator.setScale(0.01);
            return generator;
        });
    }
}
