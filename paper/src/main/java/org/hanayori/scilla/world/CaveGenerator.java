package org.hanayori.scilla.world;

import org.bukkit.Material;
import org.bukkit.generator.ChunkGenerator;
import org.hanayori.scilla.config.impl.WorldConfig;

import java.util.Arrays;
import java.util.SplittableRandom;

/** Replaces the vanilla caves with tunnels and ravines shaped by the cave settings in world.yml. */
class CaveGenerator {

    /** Blocks of ground kept above caves that don't open to the surface. */
    static final int SURFACE_COVER = 8;

    private static final long CAVE_SEED_SALT = 0x5CA7E5L;
    private static final long RAVINE_SEED_SALT = 0x2A71E5L;
    private static final int RAVINE_LENGTH = 100;
    // Same heights as vanilla, measured at the middle of the ravine
    private static final int RAVINE_MIN_Y = 10;
    private static final int RAVINE_MAX_Y = 67;
    /** Cut off the bottom of round shapes for a flat floor that is easy to walk on. */
    private static final double FLOOR_CUT = 0.7;
    private static final int ENTRANCE_TOP = 128;
    private static final double ENTRANCE_STEP = Math.sqrt(0.5); // 45 degrees

    private final double frequency;
    private final int tunnels;
    private final double minSize;
    private final double maxSize;
    private final int length;
    private final int minY;
    private final int maxY;
    private final double surfaceChance;
    private final double ravineFrequency;
    private final int ravineMinDepth;
    private final int ravineMaxDepth;
    private final int ravineMinWidth;
    private final int ravineMaxWidth;
    private final int chunkReach;
    private final CenterArea coveredArea;

    /** @param coveredArea where caves must not open to the surface, or null */
    CaveGenerator(WorldConfig.Caves config, CenterArea coveredArea) {
        this.coveredArea = coveredArea;
        frequency = Math.clamp(config.getFrequency(), 0.0, 1.0);
        tunnels = Math.clamp(config.getTunnelsPerCave(), 1, 32);
        minSize = Math.clamp(config.getMinSize(), 1.0, 16.0);
        maxSize = Math.clamp(config.getMaxSize(), minSize, 16.0);
        length = Math.clamp(config.getLength(), 1, 256);
        minY = Math.clamp(config.getMinY(), -64, ENTRANCE_TOP);
        maxY = Math.clamp(config.getMaxY(), minY, 320);
        surfaceChance = Math.clamp(config.getSurfaceChance(), 0.0, 1.0);

        ravineFrequency = Math.clamp(config.getRavineFrequency(), 0.0, 1.0);
        ravineMinDepth = Math.clamp(config.getRavineMinDepth(), 4, 128);
        ravineMaxDepth = Math.clamp(config.getRavineMaxDepth(), ravineMinDepth, 128);
        ravineMinWidth = Math.clamp(config.getRavineMinWidth(), 2, 32);
        ravineMaxWidth = Math.clamp(config.getRavineMaxWidth(), ravineMinWidth, 32);

        double reach = maxSize + (surfaceChance > 0 ? Math.max(length, ENTRANCE_TOP - minY) : length);
        if (ravineFrequency > 0) {
            reach = Math.max(reach, RAVINE_LENGTH + ravineMaxWidth / 2.0);
        }
        chunkReach = (int) Math.ceil(reach / 16.0);
    }

    static CaveGenerator fromConfig(WorldConfig.Caves config, CenterArea coveredArea) {
        return config != null && config.isEnabled() ? new CaveGenerator(config, coveredArea) : null;
    }

    /**
     * Fills the caves that are part of the vanilla terrain. Must run before the surface is built, so the
     * filled stone still turns into grass, deepslate, etc.
     */
    void fillVanillaCaves(ChunkGenerator.ChunkData chunkData) {
        int bottom = chunkData.getMinHeight();
        for (int dx = 0; dx < 16; dx++) {
            for (int dz = 0; dz < 16; dz++) {
                int top = findTop(chunkData, dx, dz);
                int floor = findFloor(chunkData, dx, top, dz);
                // Natural terrain below sea level is under water, so anything else is an open cave.
                // ponytail: cave openings above sea level keep a shallow hollow, because the terrain
                // height without caves isn't available through the API
                int fillTop = top < OceanTerrainReplacer.SEA_LEVEL ? OceanTerrainReplacer.SEA_LEVEL : floor;
                for (int y = bottom; y <= fillTop; y++) {
                    if (!isSolid(chunkData.getType(dx, y, dz))) {
                        chunkData.setBlock(dx, y, dz, Material.STONE);
                    }
                }
            }
        }
    }

    /**
     * Carves every cave that reaches this chunk. A cave only depends on the seed and the chunk it starts
     * in, so its parts line up no matter in which order the chunks generate.
     */
    void carve(long seed, int chunkX, int chunkZ, boolean allowOpenings, ChunkGenerator.ChunkData chunkData) {
        int[] floors = new int[256];
        boolean wet = false;
        for (int dx = 0; dx < 16; dx++) {
            for (int dz = 0; dz < 16; dz++) {
                int top = findTop(chunkData, dx, dz);
                Material type = chunkData.getType(dx, top, dz);
                wet |= type == Material.WATER || type == Material.ICE;
                floors[dx << 4 | dz] = findFloor(chunkData, dx, top, dz);
            }
        }
        boolean open = allowOpenings && !wet;
        // Stay below the lowest point near water, so caves don't leave floating water
        int[] ceilings = computeCeilings(floors, open ? 4 : 15);
        int[] openCeilings = computeOpenCeilings(seed, chunkX, chunkZ, ceilings);
        Carver carver = new Carver(chunkX << 4, chunkZ << 4, ceilings, openCeilings, chunkData);

        for (int x = chunkX - chunkReach; x <= chunkX + chunkReach; x++) {
            for (int z = chunkZ - chunkReach; z <= chunkZ + chunkReach; z++) {
                long chunkSeed = seed ^ (x * 341873128712L + z * 132897987541L);
                SplittableRandom random = new SplittableRandom(chunkSeed ^ CAVE_SEED_SALT);
                if (random.nextDouble() < frequency) {
                    carveCave(random, x << 4, z << 4, open, carver);
                }
                // Separate random, so ravine settings don't move the caves
                SplittableRandom ravineRandom = new SplittableRandom(chunkSeed ^ RAVINE_SEED_SALT);
                if (ravineRandom.nextDouble() < ravineFrequency) {
                    carveRavine(ravineRandom, x << 4, z << 4, open, carver);
                }
            }
        }
    }

    private void carveCave(SplittableRandom random, int baseX, int baseZ, boolean open, Carver carver) {
        double startX = baseX + random.nextInt(16);
        double startY = random.nextInt(minY, maxY + 1);
        double startZ = baseZ + random.nextInt(16);

        for (int i = 0; i < tunnels; i++) {
            carveTunnel(random, startX, startY, startZ, carver);
        }
        if (open && random.nextDouble() < surfaceChance) {
            carveEntrance(random, startX, startY, startZ, carver);
        }
    }

    private void carveTunnel(SplittableRandom random, double x, double y, double z, Carver carver) {
        double yaw = random.nextDouble(Math.PI * 2);
        double pitch = random.nextDouble(-0.25, 0.25);
        double yawChange = 0;
        double pitchChange = 0;
        double phase = random.nextDouble(Math.PI * 2);

        for (int step = 0; step < length; step++) {
            double size = sizeAt(phase, step);
            carver.carve(x, y, z, size, size, false);
            x += Math.cos(yaw) * Math.cos(pitch);
            y = Math.max(minY, y + Math.sin(pitch));
            z += Math.sin(yaw) * Math.cos(pitch);
            yaw += yawChange * 0.1;
            pitch = pitch * 0.9 + pitchChange * 0.1;
            yawChange = yawChange * 0.75 + (random.nextDouble() - random.nextDouble()) * random.nextDouble() * 4;
            pitchChange = pitchChange * 0.9 + (random.nextDouble() - random.nextDouble()) * random.nextDouble() * 2;
        }
    }

    /** Climbs from the start of a cave until it is above the ground. */
    private void carveEntrance(SplittableRandom random, double x, double y, double z, Carver carver) {
        double yaw = random.nextDouble(Math.PI * 2);
        double phase = random.nextDouble(Math.PI * 2);

        for (int step = 0; y <= ENTRANCE_TOP; step++) {
            double size = sizeAt(phase, step);
            carver.carve(x, y, z, size, size, true);
            x += Math.cos(yaw) * ENTRANCE_STEP;
            y += ENTRANCE_STEP;
            z += Math.sin(yaw) * ENTRANCE_STEP;
            yaw += random.nextDouble(-0.1, 0.1);
        }
    }

    private void carveRavine(SplittableRandom random, int baseX, int baseZ, boolean open, Carver carver) {
        double x = baseX + random.nextInt(16);
        double y = random.nextInt(RAVINE_MIN_Y, RAVINE_MAX_Y + 1);
        double z = baseZ + random.nextInt(16);
        double yaw = random.nextDouble(Math.PI * 2);
        double yawChange = 0;
        int depth = random.nextInt(ravineMinDepth, ravineMaxDepth + 1);
        int maxWidth = random.nextInt(ravineMinWidth, ravineMaxWidth + 1);

        for (int step = 0; step < RAVINE_LENGTH; step++) {
            // Narrow and shallow at both ends
            double scale = Math.sin(Math.PI * (step + 0.5) / RAVINE_LENGTH);
            double width = Math.max(1.0, maxWidth / 2.0 * scale);
            double height = Math.max(1.0, depth / (1 + FLOOR_CUT) * scale);
            carver.carve(x, y, z, width, height, open);
            x += Math.cos(yaw);
            z += Math.sin(yaw);
            yaw += yawChange * 0.05;
            yawChange = yawChange * 0.5 + (random.nextDouble() - random.nextDouble()) * random.nextDouble() * 4;
        }
    }

    private double sizeAt(double phase, int step) {
        return minSize + (maxSize - minSize) * (0.5 + 0.5 * Math.sin(phase + step * 0.1));
    }

    private static int[] computeCeilings(int[] floors, int radius) {
        int[] ceilings = new int[256];
        Arrays.fill(ceilings, Integer.MAX_VALUE);
        for (int dx = 0; dx < 16; dx++) {
            for (int dz = 0; dz < 16; dz++) {
                int index = dx << 4 | dz;
                for (int nx = Math.max(0, dx - radius); nx <= Math.min(15, dx + radius); nx++) {
                    for (int nz = Math.max(0, dz - radius); nz <= Math.min(15, dz + radius); nz++) {
                        ceilings[index] = Math.min(ceilings[index], floors[nx << 4 | nz] - SURFACE_COVER);
                    }
                }
            }
        }
        return ceilings;
    }

    /** The ceilings for caves that may open to the surface: no limit, except in the covered area. */
    private int[] computeOpenCeilings(long seed, int chunkX, int chunkZ, int[] ceilings) {
        int[] openCeilings = new int[256];
        Arrays.fill(openCeilings, Integer.MAX_VALUE);
        if (coveredArea != null && coveredArea.mayTouchChunk(chunkX, chunkZ)) {
            for (int i = 0; i < 256; i++) {
                if (coveredArea.contains(seed, (chunkX << 4) + (i >> 4), (chunkZ << 4) + (i & 15))) {
                    openCeilings[i] = ceilings[i];
                }
            }
        }
        return openCeilings;
    }

    static int findTop(ChunkGenerator.ChunkData chunkData, int dx, int dz) {
        int y = chunkData.getMaxHeight() - 1;
        while (y > chunkData.getMinHeight() && OceanTerrainReplacer.isAir(chunkData.getType(dx, y, dz))) {
            y--;
        }
        return y;
    }

    private static int findFloor(ChunkGenerator.ChunkData chunkData, int dx, int top, int dz) {
        int y = top;
        while (y > chunkData.getMinHeight() && !isSolid(chunkData.getType(dx, y, dz))) {
            y--;
        }
        return y;
    }

    static boolean isSolid(Material type) {
        return type != Material.WATER && type != Material.LAVA && !OceanTerrainReplacer.isAir(type);
    }

    private record Carver(
            int baseX, int baseZ, int[] ceilings, int[] openCeilings, ChunkGenerator.ChunkData chunkData) {

        void carve(double x, double y, double z, double size, double height, boolean open) {
            int fromX = Math.max(0, (int) Math.floor(x - size) - baseX);
            int toX = Math.min(15, (int) Math.floor(x + size) - baseX);
            int fromZ = Math.max(0, (int) Math.floor(z - size) - baseZ);
            int toZ = Math.min(15, (int) Math.floor(z + size) - baseZ);
            if (fromX > toX || fromZ > toZ) {
                return;
            }

            int bottom = chunkData.getMinHeight();
            int lavaLevel = bottom + 10; // same as vanilla
            int fromY = Math.max(bottom + 1, (int) Math.floor(y - height * FLOOR_CUT));
            int highestY = Math.min(chunkData.getMaxHeight() - 1, (int) Math.floor(y + height));
            for (int dx = fromX; dx <= toX; dx++) {
                for (int dz = fromZ; dz <= toZ; dz++) {
                    int toY = Math.min(highestY, (open ? openCeilings : ceilings)[dx << 4 | dz]);
                    for (int blockY = fromY; blockY <= toY; blockY++) {
                        double distX = (baseX + dx + 0.5 - x) / size;
                        double distY = (blockY + 0.5 - y) / height;
                        double distZ = (baseZ + dz + 0.5 - z) / size;
                        if (distX * distX + distY * distY + distZ * distZ >= 1) {
                            continue;
                        }
                        Material type = chunkData.getType(dx, blockY, dz);
                        if (isSolid(type) && type != Material.BEDROCK) {
                            chunkData.setBlock(
                                    dx, blockY, dz, blockY <= lavaLevel ? Material.LAVA : Material.CAVE_AIR);
                        }
                    }
                }
            }
        }
    }
}
