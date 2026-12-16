package org.hanayori.scilla.manager.border;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
}
