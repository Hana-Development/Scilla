package org.hanayori.scilla.border;

import org.hanayori.scilla.config.impl.MainConfig;
import org.hanayori.scilla.game.GameState;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BorderServiceTest {

    @Test
    void positionsWorldBorderOnePixelBehindBedrockFrontFaceOnAllSides() {
        double onePixel = 1.0 / 16.0;
        double center = BorderService.WORLD_BORDER_CENTER;

        for (int radius : new int[] {1, 25, 100, 500, 1000}) {
            double size = BorderService.calculateWorldBorderSize(radius);
            double halfSize = size / 2.0;

            double minEdge = center - halfSize;
            double maxEdge = center + halfSize;

            // Negative bedrock wall occupies [-radius, -radius + 1]; front face is at (-radius + 1).
            // 1 px behind front face is (-radius + 1) - 1/16.
            assertEquals(-radius + 1.0 - onePixel, minEdge, 1e-9);

            // Positive bedrock wall occupies [radius, radius + 1]; front face is at (+radius).
            // 1 px behind front face is (+radius) + 1/16.
            assertEquals(radius + onePixel, maxEdge, 1e-9);
        }
    }

    @Test
    void identifiesOnlyConfiguredGameWorlds() {
        assertTrue(BorderService.isGameWorld("uhc_game", "uhc_game", "uhc_nether", false));
        assertFalse(BorderService.isGameWorld("uhc_nether", "uhc_game", "uhc_nether", false));
        assertTrue(BorderService.isGameWorld("uhc_nether", "uhc_game", "uhc_nether", true));

        assertFalse(BorderService.isGameWorld("world", "uhc_game", "uhc_nether", true));
        assertFalse(BorderService.isGameWorld("practice", "uhc_game", "uhc_nether", true));
        assertFalse(BorderService.isGameWorld(null, "uhc_game", "uhc_nether", true));
    }

    @Test
    void resolvesWorldBorderRadiusOnlyForActiveGameWorlds() {
        Map<String, Integer> radii = Map.of("uhc_game", 500, "uhc_nether", 250, "world", 500);

        assertEquals(500, BorderService.resolveWorldBorderRadius(true, "uhc_game", "uhc_game", "uhc_nether", true, radii));
        assertEquals(250, BorderService.resolveWorldBorderRadius(true, "uhc_nether", "uhc_game", "uhc_nether", true, radii));

        assertNull(BorderService.resolveWorldBorderRadius(true, "world", "uhc_game", "uhc_nether", true, radii));
        assertNull(BorderService.resolveWorldBorderRadius(true, "uhc_nether", "uhc_game", "uhc_nether", false, radii));
        assertNull(BorderService.resolveWorldBorderRadius(false, "uhc_game", "uhc_game", "uhc_nether", true, radii));
    }

    @Test
    void resolvesSpawnBorderRadiusForActiveGameWorldsOnly() {
        assertNull(BorderService.resolveSpawnBorderRadius(
                GameState.LOBBY, "uhc_game", "uhc_game", "uhc_nether", true, 500, 2));
        assertEquals(
                500,
                BorderService.resolveSpawnBorderRadius(
                        GameState.SCATTERING, "uhc_game", "uhc_game", "uhc_nether", true, 500, 2));
        assertEquals(
                500,
                BorderService.resolveSpawnBorderRadius(
                        GameState.INGAME, "uhc_game", "uhc_game", "uhc_nether", true, 500, 2));
        assertEquals(
                250,
                BorderService.resolveSpawnBorderRadius(
                        GameState.INGAME, "uhc_nether", "uhc_game", "uhc_nether", true, 500, 2));
        assertEquals(
                500,
                BorderService.resolveSpawnBorderRadius(
                        GameState.ENDING, "uhc_game", "uhc_game", "uhc_nether", true, 500, 2));

        assertNull(BorderService.resolveSpawnBorderRadius(
                GameState.INGAME, "uhc_nether", "uhc_game", "uhc_nether", false, 500, 2));
        assertNull(BorderService.resolveSpawnBorderRadius(
                GameState.INGAME, "world", "uhc_game", "uhc_nether", true, 500, 2));
        assertNull(BorderService.resolveSpawnBorderRadius(
                GameState.INGAME, "uhc_game", "uhc_game", "uhc_nether", true, 0, 2));
    }

    @Test
    void checksSpawnCoordinatesAgainstVirtualBorderBounds() {
        int radius = 500;

        assertTrue(BorderService.isWithinBorderBounds(0.5, 0.5, radius));
        assertTrue(BorderService.isWithinBorderBounds(-498.5, 499.5, radius));
        assertTrue(BorderService.isWithinBorderBounds(499.5, -498.5, radius));

        // On top of or beyond the bedrock wall at +/-radius should be treated as outside.
        assertFalse(BorderService.isWithinBorderBounds(-499.5, 0.5, radius));
        assertFalse(BorderService.isWithinBorderBounds(500.5, 0.5, radius));
        assertFalse(BorderService.isWithinBorderBounds(0.5, -499.5, radius));
        assertFalse(BorderService.isWithinBorderBounds(0.5, 500.5, radius));
        assertFalse(BorderService.isWithinBorderBounds(600.0, 0.0, radius));
    }

    @Test
    void nobodyTouchingTheWallColumnsCountsAsInside() {
        // The wall takes blocks -50 and 50, so the free space is x -49 to 50, minus half a body on each side.
        for (double inside : new double[] {0.5, -48.5, 49.5}) {
            assertTrue(BorderService.isInBorder(inside, 0.5, 50));
            assertTrue(BorderService.isInBorder(0.5, inside, 50));
        }
        for (double wall : new double[] {-49.5, -48.9, 49.9, 50.5}) {
            assertFalse(BorderService.isInBorder(wall, 0.5, 50));
            assertFalse(BorderService.isInBorder(0.5, wall, 50));
        }
    }

    @Test
    void defaultsBedrockBorderHeightToEight() {
        MainConfig.Border.BedrockBorder bedrockBorder = new MainConfig.Border.BedrockBorder();
        assertEquals(8, bedrockBorder.getHeight());
    }

    @Test
    void groupsPerimeterColumnsByChunkWithoutDuplicates() {
        assertTrue(BorderService.groupPerimeterColumnsByChunk(-1).isEmpty());

        List<BorderService.ChunkColumnBatch> zeroRadius = BorderService.groupPerimeterColumnsByChunk(0);
        assertEquals(1, zeroRadius.size());
        assertEquals(List.of(new BorderService.ColumnCoord(0, 0)), zeroRadius.getFirst().columns());

        for (int radius : new int[] {1, 16, 25, 100}) {
            List<BorderService.ChunkColumnBatch> batches = BorderService.groupPerimeterColumnsByChunk(radius);
            Set<BorderService.ColumnCoord> seenColumns = new HashSet<>();
            Set<Long> seenChunks = new HashSet<>();

            for (BorderService.ChunkColumnBatch batch : batches) {
                long chunkKey = (((long) batch.chunkX()) << 32) | (batch.chunkZ() & 0xFFFFFFFFL);
                assertTrue(seenChunks.add(chunkKey), "Duplicate chunk batch for radius " + radius);
                assertFalse(batch.columns().isEmpty());

                for (BorderService.ColumnCoord col : batch.columns()) {
                    assertEquals(batch.chunkX(), col.x() >> 4);
                    assertEquals(batch.chunkZ(), col.z() >> 4);
                    assertTrue(Math.abs(col.x()) == radius || Math.abs(col.z()) == radius);
                    assertTrue(Math.abs(col.x()) <= radius && Math.abs(col.z()) <= radius);
                    assertTrue(seenColumns.add(col), "Duplicate perimeter column " + col);
                }
            }

            assertEquals(8 * radius, seenColumns.size());
        }
    }
}
