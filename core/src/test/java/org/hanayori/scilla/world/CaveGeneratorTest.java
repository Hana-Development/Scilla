package org.hanayori.scilla.world;

import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.generator.ChunkGenerator;
import org.hanayori.scilla.config.impl.WorldConfig;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CaveGeneratorTest {

    private static final int GROUND = 70;

    @Test
    void fillsVanillaCavesButKeepsSurfaceWater() {
        Chunk chunk = new Chunk(GROUND);
        chunk.fill(0, 10, 20, Material.CAVE_AIR); // closed cave
        chunk.fill(0, -60, -55, Material.LAVA);
        chunk.fill(1, 41, GROUND, Material.AIR); // ocean above a flooded cave
        chunk.fill(1, 41, 62, Material.WATER);
        chunk.fill(1, 10, 20, Material.WATER);
        chunk.fill(2, 11, GROUND, Material.AIR); // cave that is open to the sky

        new CaveGenerator(new WorldConfig.Caves(), null).fillVanillaCaves(chunk.data());

        assertEquals(0, chunk.countNotStone(0, -64, GROUND));
        assertEquals(0, chunk.countNotStone(1, -64, 40));
        assertEquals(Material.WATER, chunk.get(1, 41, 0));
        assertEquals(Material.WATER, chunk.get(1, 62, 0));
        assertEquals(0, chunk.countNotStone(2, -64, 62));
        assertEquals(Material.AIR, chunk.get(2, 63, 0));
    }

    @Test
    void frequencyAndSizeControlHowMuchIsCarved() {
        WorldConfig.Caves config = new WorldConfig.Caves();
        config.setRavineFrequency(0);
        int normal = carve(config, true)[0];
        assertTrue(normal > 0);
        assertEquals(normal, carve(config, true)[0]); // same seed, same caves

        config.setFrequency(0.5);
        assertTrue(carve(config, true)[0] > normal);
        config.setFrequency(0);
        assertEquals(0, carve(config, true)[0]);

        config.setFrequency(0.15);
        config.setMinSize(1);
        config.setMaxSize(2);
        assertTrue(carve(config, true)[0] < normal);
    }

    @Test
    void surfaceChanceControlsEntrances() {
        WorldConfig.Caves config = new WorldConfig.Caves();
        config.setRavineFrequency(0);
        config.setSurfaceChance(0);
        assertEquals(0, carve(config, true)[1]);
        config.setSurfaceChance(1);
        assertTrue(carve(config, true)[1] > 0);
        assertEquals(0, carve(config, false)[1]); // near water
    }

    @Test
    void ravineSettingsControlRavines() {
        WorldConfig.Caves config = new WorldConfig.Caves();
        config.setFrequency(0);
        config.setRavineFrequency(0.05);
        config.setRavineMinDepth(20);
        config.setRavineMaxDepth(40);
        config.setRavineMinWidth(4);
        config.setRavineMaxWidth(8);
        int[] normal = carve(config, true);
        assertTrue(normal[0] > 0);
        assertTrue(normal[1] > 0); // some are open at the surface
        assertEquals(0, carve(config, false)[1]); // near water

        // Raising only the maximum makes some ravines bigger, raising the minimum too makes all of them bigger
        config.setRavineMaxWidth(16);
        int wider = carve(config, true)[0];
        assertTrue(wider > normal[0]);
        config.setRavineMinWidth(16);
        assertTrue(carve(config, true)[0] > wider);

        config.setRavineMinWidth(4);
        config.setRavineMaxWidth(8);
        config.setRavineMaxDepth(80);
        int deeper = carve(config, true)[0];
        assertTrue(deeper > normal[0]);
        config.setRavineMinDepth(80);
        assertTrue(carve(config, true)[0] > deeper);
        config.setRavineFrequency(0);
        assertEquals(0, carve(config, true)[0]);
    }

    @Test
    void coveredAreaHasNoEntrancesOrOpenRavines() {
        WorldConfig.Caves config = new WorldConfig.Caves();
        config.setSurfaceChance(1);
        config.setRavineFrequency(0.05);
        CenterArea center = new CenterArea(100);
        CaveGenerator open = new CaveGenerator(config, null);
        CaveGenerator covered = new CaveGenerator(config, center);

        int openedInside = 0;
        int openedOutside = 0;
        for (int chunkX = 0; chunkX < 12; chunkX++) {
            for (int chunkZ = 0; chunkZ < 12; chunkZ++) {
                Chunk before = new Chunk(GROUND);
                open.carve(42L, chunkX, chunkZ, true, before.data());
                Chunk after = new Chunk(GROUND);
                covered.carve(42L, chunkX, chunkZ, true, after.data());
                for (int dx = 0; dx < 16; dx++) {
                    for (int dz = 0; dz < 16; dz++) {
                        boolean opened = before.get(dx, GROUND, dz) != Material.STONE;
                        if (center.contains(42L, (chunkX << 4) + dx, (chunkZ << 4) + dz)) {
                            openedInside += opened ? 1 : 0;
                            for (int y = GROUND - CaveGenerator.SURFACE_COVER + 1; y <= GROUND; y++) {
                                assertEquals(Material.STONE, after.get(dx, y, dz));
                            }
                        } else {
                            openedOutside += opened ? 1 : 0;
                            assertEquals(before.get(dx, GROUND, dz), after.get(dx, GROUND, dz));
                        }
                    }
                }
            }
        }
        assertTrue(openedInside > 0); // the setting had something to cover
        assertTrue(openedOutside > 0);
    }

    @Test
    void invalidSettingsAreClamped() {
        WorldConfig.Caves config = new WorldConfig.Caves(true, 5, -1, 20, -3, 0, -500, 500, 9, 5, 999, -1, 999, -1);
        Chunk chunk = new Chunk(GROUND);
        new CaveGenerator(config, null).carve(42L, 0, 0, true, chunk.data());
        assertTrue(chunk.countNotStone(0, -64, GROUND) > 0);
    }

    @Test
    void customCavesReplaceVanillaOnesOnlyWhenEnabled() {
        WorldConfig.WorldGeneratorConfig config = WorldConfig.WorldGeneratorConfig.defaultOverworld();
        assertTrue(ScillaChunkGenerator.fromConfig(World.Environment.NORMAL, config, null).shouldGenerateCaves());

        config.getCaves().setEnabled(true);
        config.getCenterBiome().setEnabled(false);
        assertFalse(ScillaChunkGenerator.fromConfig(World.Environment.NORMAL, config, null).shouldGenerateCaves());
    }

    /** Carves 12x12 chunks and returns the carved blocks: in total, and in the ground cover. */
    private static int[] carve(WorldConfig.Caves config, boolean allowOpenings) {
        CaveGenerator generator = new CaveGenerator(config, null);
        int[] carved = new int[2];
        for (int chunkX = 0; chunkX < 12; chunkX++) {
            for (int chunkZ = 0; chunkZ < 12; chunkZ++) {
                Chunk chunk = new Chunk(GROUND);
                generator.carve(42L, chunkX, chunkZ, allowOpenings, chunk.data());
                for (int dx = 0; dx < 16; dx++) {
                    carved[0] += chunk.countNotStone(dx, -64, GROUND);
                    carved[1] += chunk.countNotStone(dx, GROUND - CaveGenerator.SURFACE_COVER + 1, GROUND);
                }
            }
        }
        return carved;
    }

    static class Chunk {

        private final Material[][][] blocks = new Material[16][16][384];

        Chunk(int ground) {
            for (int dx = 0; dx < 16; dx++) {
                for (int dz = 0; dz < 16; dz++) {
                    Arrays.fill(blocks[dx][dz], 0, ground + 65, Material.STONE);
                    Arrays.fill(blocks[dx][dz], ground + 65, 384, Material.AIR);
                }
            }
        }

        Material get(int dx, int y, int dz) {
            return blocks[dx][dz][y + 64];
        }

        void fill(int dx, int fromY, int toY, Material type) {
            for (int dz = 0; dz < 16; dz++) {
                Arrays.fill(blocks[dx][dz], fromY + 64, toY + 65, type);
            }
        }

        int countNotStone(int dx, int fromY, int toY) {
            int count = 0;
            for (int dz = 0; dz < 16; dz++) {
                for (int y = fromY; y <= toY; y++) {
                    if (get(dx, y, dz) != Material.STONE) {
                        count++;
                    }
                }
            }
            return count;
        }

        ChunkGenerator.ChunkData data() {
            return (ChunkGenerator.ChunkData) Proxy.newProxyInstance(
                    CaveGeneratorTest.class.getClassLoader(),
                    new Class<?>[] {ChunkGenerator.ChunkData.class},
                    (self, method, args) -> switch (method.getName()) {
                        case "getMinHeight" -> -64;
                        case "getMaxHeight" -> 320;
                        case "getType" -> get((int) args[0], (int) args[1], (int) args[2]);
                        case "setBlock" -> {
                            blocks[(int) args[0]][(int) args[2]][(int) args[1] + 64] = (Material) args[3];
                            yield null;
                        }
                        case "setRegion" -> {
                            for (int dx = (int) args[0]; dx < (int) args[3]; dx++) {
                                for (int dz = (int) args[2]; dz < (int) args[5]; dz++) {
                                    Arrays.fill(
                                            blocks[dx][dz], (int) args[1] + 64, (int) args[4] + 64, (Material) args[6]);
                                }
                            }
                            yield null;
                        }
                        default -> throw new UnsupportedOperationException(method.getName());
                    });
        }
    }
}
