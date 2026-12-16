package org.hanayori.scilla.manager.world;

import lombok.Getter;
import org.bukkit.Material;
import org.bukkit.generator.BlockPopulator;
import org.bukkit.generator.LimitedRegion;
import org.bukkit.generator.WorldInfo;
import org.hanayori.scilla.config.impl.WorldConfig;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class CustomOrePopulator extends BlockPopulator {

    private final List<WorldConfig.OreConfig> ores;

    @Getter
    private final Set<Material> vanillaToStrip;

    public CustomOrePopulator(List<WorldConfig.OreConfig> ores) {
        this.ores = List.copyOf(ores);
        Set<Material> toStrip = EnumSet.noneOf(Material.class);
        for (WorldConfig.OreConfig ore : this.ores) {
            if (ore.isEnabled() && ore.isReplaceVanilla()) {
                if (isValidBlock(ore.getMaterial())) {
                    toStrip.add(ore.getMaterial());
                }
                if (isValidBlock(ore.getDeepslateMaterial())) {
                    toStrip.add(ore.getDeepslateMaterial());
                }
            }
        }
        this.vanillaToStrip = Collections.unmodifiableSet(toStrip);
    }

    public static CustomOrePopulator fromConfig(WorldConfig.Ores oresConfig) {
        if (oresConfig == null || !oresConfig.isEnabled() || oresConfig.getEntries() == null) {
            return null;
        }
        List<WorldConfig.OreConfig> active = new ArrayList<>();
        for (WorldConfig.OreConfig ore : oresConfig.getEntries().values()) {
            if (ore != null && ore.isEnabled() && isValidBlock(ore.getMaterial())) {
                active.add(ore);
            }
        }
        return active.isEmpty() ? null : new CustomOrePopulator(active);
    }

    static boolean isValidBlock(Material material) {
        return material != null
                && material != Material.AIR
                && material != Material.CAVE_AIR
                && material != Material.VOID_AIR;
    }

    static Material resolveReplacementForHost(Material host, WorldConfig.OreConfig ore) {
        if (host == Material.STONE
                || host == Material.GRANITE
                || host == Material.DIORITE
                || host == Material.ANDESITE) {
            return ore.getMaterial();
        }
        if (host == Material.DEEPSLATE || host == Material.TUFF) {
            return isValidBlock(ore.getDeepslateMaterial()) ? ore.getDeepslateMaterial() : ore.getMaterial();
        }
        return null;
    }

    static Material resolveStripReplacement(Material oreBlock, int y) {
        return oreBlock.name().startsWith("DEEPSLATE_") || y < 0 ? Material.DEEPSLATE : Material.STONE;
    }

    @Override
    public void populate(WorldInfo worldInfo, Random random, int chunkX, int chunkZ, LimitedRegion region) {
        int baseX = chunkX << 4;
        int baseZ = chunkZ << 4;
        int worldMinY = worldInfo.getMinHeight();
        int worldMaxY = worldInfo.getMaxHeight() - 1;

        if (!vanillaToStrip.isEmpty()) {
            stripVanillaOres(baseX, baseZ, worldMinY, worldMaxY, region);
        }

        for (WorldConfig.OreConfig ore : ores) {
            if (!ore.isEnabled()
                    || ore.getVeinsPerChunk() <= 0
                    || ore.getVeinSize() <= 0
                    || ore.getChance() <= 0.0) {
                continue;
            }

            int minY = Math.max(worldMinY, ore.getMinY());
            int maxY = Math.min(worldMaxY, ore.getMaxY());
            if (minY > maxY) {
                continue;
            }

            int ySpan = maxY - minY + 1;
            for (int i = 0; i < ore.getVeinsPerChunk(); i++) {
                if (ore.getChance() < 1.0 && random.nextDouble() >= ore.getChance()) {
                    continue;
                }

                int startX = baseX + random.nextInt(16);
                int startY = minY + random.nextInt(ySpan);
                int startZ = baseZ + random.nextInt(16);

                generateVein(region, random, startX, startY, startZ, minY, maxY, ore);
            }
        }
    }

    private void stripVanillaOres(int baseX, int baseZ, int minY, int maxY, LimitedRegion region) {
        for (int dx = 0; dx < 16; dx++) {
            int x = baseX + dx;
            for (int dz = 0; dz < 16; dz++) {
                int z = baseZ + dz;
                for (int y = minY; y <= maxY; y++) {
                    Material type = region.getType(x, y, z);
                    if (vanillaToStrip.contains(type)) {
                        region.setType(x, y, z, resolveStripReplacement(type, y));
                    }
                }
            }
        }
    }

    private void generateVein(
            LimitedRegion region,
            Random random,
            int startX,
            int startY,
            int startZ,
            int minY,
            int maxY,
            WorldConfig.OreConfig ore) {
        int targetSize = ore.getVeinSize();
        int maxAttempts = targetSize * 4;
        int placed = 0;

        int x = startX;
        int y = startY;
        int z = startZ;

        for (int attempt = 0; attempt < maxAttempts && placed < targetSize; attempt++) {
            if (y >= minY && y <= maxY && region.isInRegion(x, y, z)) {
                Material host = region.getType(x, y, z);
                Material replacement = resolveReplacementForHost(host, ore);
                if (replacement != null) {
                    region.setType(x, y, z, replacement);
                    placed++;
                }
            }

            // Step to a neighboring block to form an organic ore cluster
            int axis = random.nextInt(3);
            int delta = random.nextBoolean() ? 1 : -1;
            if (axis == 0) {
                x += delta;
            } else if (axis == 1) {
                y = Math.clamp(y + delta, minY, maxY);
            } else {
                z += delta;
            }
        }
    }
}
