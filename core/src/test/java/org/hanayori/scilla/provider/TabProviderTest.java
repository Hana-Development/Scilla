package org.hanayori.scilla.provider;

import org.hanayori.scilla.game.GameState;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TabProviderTest {

    @Test
    void hidesKillSuffixInTabDuringIngameAndEndingOnly() {
        assertFalse(TabProvider.shouldHideKillSuffixInTab(null));
        assertFalse(TabProvider.shouldHideKillSuffixInTab(GameState.LOBBY));
        assertFalse(TabProvider.shouldHideKillSuffixInTab(GameState.SCATTERING));
        assertTrue(TabProvider.shouldHideKillSuffixInTab(GameState.INGAME));
        assertTrue(TabProvider.shouldHideKillSuffixInTab(GameState.ENDING));
    }

    @Test
    void hidesSpectatorsFromAlivePlayersInTabList() {
        assertTrue(TabProvider.shouldShowInList(true, true));
        assertFalse(TabProvider.shouldShowInList(true, false));
        assertTrue(TabProvider.shouldShowInList(false, true));
        assertTrue(TabProvider.shouldShowInList(false, false));
    }
}
