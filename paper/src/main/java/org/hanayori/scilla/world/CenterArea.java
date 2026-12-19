package org.hanayori.scilla.world;

import org.bukkit.util.BoundingBox;
import org.bukkit.util.noise.SimplexOctaveGenerator;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The square around x:0, z:0 with an uneven edge: it always covers the configured range and reaches
 * 1 to {@link #EDGE_BUFFER} blocks past it, so the border doesn't generate as a straight line.
 */
class CenterArea {

    static final int EDGE_BUFFER = 30;

    private static final long EDGE_SEED_SALT = 0xCE27E4EDL;
    private static final double EDGE_SCALE = 0.04;

    private final int range;
    private final Map<Long, SimplexOctaveGenerator> noiseCache = new ConcurrentHashMap<>();

    CenterArea(int range) {
        this.range = Math.max(0, range);
    }

    boolean contains(long seed, int x, int z) {
        int distance = Math.max(Math.abs(x), Math.abs(z));
        if (distance <= range) {
            return true;
        }
        if (distance > range + EDGE_BUFFER) {
            return false;
        }
        double sample = getNoise(seed).noise(x, z, 0.5, 0.5, true); // [-1.0 .. 1.0]
        double normalized = Math.clamp((sample + 1.0) * 0.5, 0.0, 1.0);
        return distance <= range + 1 + normalized * (EDGE_BUFFER - 1);
    }

    boolean mayTouchChunk(int chunkX, int chunkZ) {
        int minX = chunkX << 4;
        int minZ = chunkZ << 4;
        return mayOverlap(new BoundingBox(minX, 0, minZ, minX + 15, 0, minZ + 15));
    }

    boolean mayOverlap(BoundingBox box) {
        int reach = range + EDGE_BUFFER;
        return box.getMaxX() >= -reach && box.getMinX() <= reach && box.getMaxZ() >= -reach && box.getMinZ() <= reach;
    }

    private SimplexOctaveGenerator getNoise(long seed) {
        return noiseCache.computeIfAbsent(seed, s -> createNoise(s ^ EDGE_SEED_SALT, 2, EDGE_SCALE));
    }

    static SimplexOctaveGenerator createNoise(long seed, int octaves, double scale) {
        SimplexOctaveGenerator generator = new SimplexOctaveGenerator(seed, octaves);
        generator.setScale(scale);
        return generator;
    }
}
