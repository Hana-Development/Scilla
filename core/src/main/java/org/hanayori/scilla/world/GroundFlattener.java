package org.hanayori.scilla.world;

import org.bukkit.Material;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.util.BoundingBox;

import java.util.List;

/** Lowers the hills around x:0, z:0 to gentle ground and slopes back to the normal terrain outside. */
class GroundFlattener {

    /** Ground up to this height stays as it is. */
    static final int FLAT_Y = OceanTerrainReplacer.SEA_LEVEL + 4;
    /** Distance past the range where the terrain is back to its normal height. */
    static final int SLOPE_LENGTH = 48;

    private static final double MAX_RISE = 6.0;
    private static final int STRUCTURE_MARGIN = 16;
    /** Blocks moved down together with the surface, so it keeps its grass, sand, etc. */
    private static final int SURFACE_DEPTH = 8;

    private final int range;

    GroundFlattener(int range) {
        this.range = Math.max(0, range);
    }

    /** Must run after the surface is built, because vanilla only builds it close to the original height. */
    void flatten(int chunkX, int chunkZ, List<BoundingBox> structures, ChunkGenerator.ChunkData chunkData) {
        int baseX = chunkX << 4;
        int baseZ = chunkZ << 4;
        for (int dx = 0; dx < 16; dx++) {
            for (int dz = 0; dz < 16; dz++) {
                double strength = strengthAt(baseX + dx, baseZ + dz, structures);
                if (strength > 0) {
                    lowerColumn(chunkData, dx, dz, strength);
                }
            }
        }
    }

    /** 1 where the ground is fully flat, 0 where it isn't changed. */
    double strengthAt(int x, int z, List<BoundingBox> structures) {
        double outside = (Math.max(Math.abs(x), Math.abs(z)) - range) / (double) SLOPE_LENGTH;
        // Vanilla places structures at the original height, so keep the ground below them
        double structure = OceanTerrainReplacer.distanceToStructure(x, z, structures) / STRUCTURE_MARGIN;
        double strength = Math.clamp(Math.min(1 - outside, structure), 0.0, 1.0);
        return strength * strength * (3 - 2 * strength);
    }

    /** Keeps small bumps and squeezes everything higher into a few blocks. */
    static double flatHeight(int height) {
        if (height <= FLAT_Y) {
            return height;
        }
        return FLAT_Y + MAX_RISE * (1 - Math.exp((FLAT_Y - height) / 12.0));
    }

    private static void lowerColumn(ChunkGenerator.ChunkData chunkData, int dx, int dz, double strength) {
        int top = CaveGenerator.findTop(chunkData, dx, dz);
        int target = (int) Math.round(top + (flatHeight(top) - top) * strength);
        if (target >= top) {
            return;
        }
        for (int depth = SURFACE_DEPTH - 1; depth >= 0; depth--) {
            Material type = chunkData.getType(dx, top - depth, dz);
            // Close caves that would be cut open
            chunkData.setBlock(dx, target - depth, dz, CaveGenerator.isSolid(type) ? type : Material.STONE);
        }
        chunkData.setRegion(dx, target + 1, dz, dx + 1, top + 1, dz + 1, Material.AIR);
    }
}
