package org.hanayori.scilla.manager.border;

import org.junit.jupiter.api.Test;

import java.util.Map;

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
}
