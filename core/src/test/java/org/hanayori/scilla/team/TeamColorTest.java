package org.hanayori.scilla.team;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TeamColorTest {

    @Test
    void generatesUniqueHexColorsPerTeamId() {
        Set<String> seen = new HashSet<>();
        for (int id = 0; id < 100; id++) {
            String hex = Team.generateColor(id);
            assertTrue(hex.matches("^#[0-9a-fA-F]{6}$"), "Invalid hex: " + hex);
            seen.add(hex);
        }
        assertEquals(100, seen.size());
        assertNotEquals(Team.generateColor(0, 0.1f), Team.generateColor(0, 0.6f));
    }
}
