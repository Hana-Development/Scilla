package org.hanayori.scilla.manager;

import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class WorldServiceTest {

    @Test
    void resolvesPaper26DimensionPathUnderLevelDirectory() {
        Path levelDir = Path.of("world");

        assertEquals(
                Path.of("world", "dimensions", "minecraft", "uhc_game"),
                WorldService.resolveDimensionPath(levelDir, "uhc_game"));
        assertEquals(
                Path.of("world", "dimensions", "minecraft", "uhc_nether"),
                WorldService.resolveDimensionPath(levelDir, "UHC Nether"));
        assertNull(WorldService.resolveDimensionPath(null, "uhc_game"));
        assertNull(WorldService.resolveDimensionPath(levelDir, " "));
    }
}
