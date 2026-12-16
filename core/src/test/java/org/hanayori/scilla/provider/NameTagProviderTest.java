package org.hanayori.scilla.provider;

import net.kyori.adventure.text.format.NamedTextColor;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NameTagProviderTest {

    @Test
    void extractsNearestNamedColorFromLuckPermsPrefixes() {
        assertEquals(NamedTextColor.WHITE, NameTagProvider.extractRankColor(null));
        assertEquals(NamedTextColor.WHITE, NameTagProvider.extractRankColor(""));
        assertEquals(NamedTextColor.WHITE, NameTagProvider.extractRankColor("[Plain] "));
        assertEquals(NamedTextColor.RED, NameTagProvider.extractRankColor("<red>[Admin] "));
        assertEquals(NamedTextColor.AQUA, NameTagProvider.extractRankColor("<gray>[VIP] <#55FFFF>"));
        assertEquals(NamedTextColor.GOLD, NameTagProvider.extractRankColor("&7[MVP] &6"));
        assertEquals(NamedTextColor.GREEN, NameTagProvider.extractRankColor("§7[Helper] §a"));
    }

    @Test
    void formatsLobbyPrefixToMiniMessageWithSingleTrailingSpace() {
        assertEquals("", NameTagProvider.formatLobbyPrefix(null));
        assertEquals("", NameTagProvider.formatLobbyPrefix(""));
        assertEquals("<red>[Admin] ", NameTagProvider.formatLobbyPrefix("<red>[Admin]"));
        assertEquals("<red>[Admin] ", NameTagProvider.formatLobbyPrefix("<red>[Admin] "));
        assertEquals("<red>[Admin] ", NameTagProvider.formatLobbyPrefix("&c[Admin]"));
        assertEquals("<gold>[MVP] ", NameTagProvider.formatLobbyPrefix("§6[MVP] "));
    }
}
