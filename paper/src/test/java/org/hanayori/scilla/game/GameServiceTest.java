package org.hanayori.scilla.game;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameServiceTest {

    @Test
    void keepsAWinnerWhenTheLastTwoTeamsDieTogether() {
        Map<Integer, String> teams = new HashMap<>(Map.of(0, "a", 1, "b", 2, "c"));

        assertTrue(GameService.removeUnlessLast(teams, 0));
        assertFalse(GameService.removeUnlessLast(teams, 0));

        assertTrue(GameService.removeUnlessLast(teams, 1));
        assertFalse(GameService.removeUnlessLast(teams, 2));
        assertEquals(Map.of(2, "c"), teams);
    }
}
