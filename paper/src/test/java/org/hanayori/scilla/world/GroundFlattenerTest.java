package org.hanayori.scilla.world;

import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.util.BoundingBox;
import org.hanayori.scilla.config.impl.WorldConfig;
import org.hanayori.scilla.world.CaveGeneratorTest.Chunk;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GroundFlattenerTest {

    private static final int HILL = 100;

    @Test
    void keepsLowGroundAndSqueezesHills() {
        assertEquals(60, GroundFlattener.flatHeight(60));
        assertEquals(GroundFlattener.FLAT_Y, GroundFlattener.flatHeight(GroundFlattener.FLAT_Y));
        for (int height = 60; height < 250; height++) {
            double step = GroundFlattener.flatHeight(height + 1) - GroundFlattener.flatHeight(height);
            assertTrue(step >= 0 && step <= 1);
        }
        assertTrue(GroundFlattener.flatHeight(250) <= GroundFlattener.FLAT_Y + 6);
    }

    @Test
    void lowersHillWithItsSurfaceAndClosesCaves() {
        Chunk chunk = flatten(0, List.of());
        int top = topOf(chunk);
        assertTrue(top > GroundFlattener.FLAT_Y && top <= GroundFlattener.FLAT_Y + 6);
        assertEquals(Material.GRASS_BLOCK, chunk.get(0, top, 0));
        assertEquals(Material.DIRT, chunk.get(0, top - 1, 0));
        for (int y = top - 7; y <= top; y++) {
            assertTrue(CaveGenerator.isSolid(chunk.get(0, y, 0)));
        }
    }

    @Test
    void slopesBackToNormalTerrainOutsideTheRange() {
        int previous = topOf(flatten(0, List.of()));
        for (int chunkX = 1; chunkX < 12; chunkX++) {
            int top = topOf(flatten(chunkX, List.of()));
            assertTrue(top >= previous);
            previous = top;
        }
        assertEquals(HILL, previous);
        assertEquals(0, new GroundFlattener(100).strengthAt(-148, 0, List.of()));
        assertEquals(1, new GroundFlattener(100).strengthAt(-100, 100, List.of()));
    }

    @Test
    void keepsTheGroundBelowStructures() {
        assertEquals(HILL, topOf(flatten(0, List.of(new BoundingBox(-5, -1, -5, 20, 1, 20)))));
    }

    @Test
    void onlyRunsWhenEnabled() {
        WorldConfig.WorldGeneratorConfig config = WorldConfig.WorldGeneratorConfig.defaultOverworld();
        config.getCenterBiome().setDryLand(false);
        assertEquals(HILL, topOf(generateSurface(config)));
        config.getCenterBiome().setFlatGround(true);
        assertTrue(topOf(generateSurface(config)) < HILL);
    }

    private static Chunk generateSurface(WorldConfig.WorldGeneratorConfig config) {
        Chunk chunk = hill();
        ScillaChunkGenerator.fromConfig(World.Environment.NORMAL, config, null)
                .generateSurface(null, null, 0, 0, chunk.data());
        return chunk;
    }

    private static Chunk flatten(int chunkX, List<BoundingBox> structures) {
        Chunk chunk = hill();
        new GroundFlattener(100).flatten(chunkX, 0, structures, chunk.data());
        return chunk;
    }

    /** A grass hill with a cave at the height where the new ground will be. */
    private static Chunk hill() {
        Chunk chunk = new Chunk(HILL);
        chunk.fill(0, HILL - 3, HILL - 1, Material.DIRT);
        chunk.fill(0, HILL, HILL, Material.GRASS_BLOCK);
        chunk.fill(0, 55, 74, Material.CAVE_AIR);
        return chunk;
    }

    private static int topOf(Chunk chunk) {
        return CaveGenerator.findTop(chunk.data(), 0, 0);
    }
}
