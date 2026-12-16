package org.hanayori.scilla.provider;

import org.hanayori.scilla.config.impl.ScoreboardConfig;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class BossBarServiceTest {

    @Test
    void calculatesClampedBossBarProgress() {
        assertEquals(0.0f, BossBarService.calculateProgress(0L, 20_000L));
        assertEquals(0.0f, BossBarService.calculateProgress(-500L, 20_000L));
        assertEquals(0.0f, BossBarService.calculateProgress(10_000L, 0L));
        assertEquals(0.5f, BossBarService.calculateProgress(10_000L, 20_000L), 0.0001f);
        assertEquals(1.0f, BossBarService.calculateProgress(20_000L, 20_000L), 0.0001f);
        assertEquals(1.0f, BossBarService.calculateProgress(25_000L, 20_000L), 0.0001f);
    }

    @Test
    void formatsWholeSecondsCeiling() {
        assertEquals("0", BossBarService.formatWholeSeconds(0L));
        assertEquals("0", BossBarService.formatWholeSeconds(-100L));
        assertEquals("1", BossBarService.formatWholeSeconds(1L));
        assertEquals("1", BossBarService.formatWholeSeconds(1000L));
        assertEquals("20", BossBarService.formatWholeSeconds(19_400L));
        assertEquals("30", BossBarService.formatWholeSeconds(30_000L));
    }

    @Test
    void formatsBossBarTitles() {
        assertEquals(
                "<green><b>No Clean</b> <white>» Invincible for <green>13s",
                BossBarService.formatNoCleanTitle(
                        "<green><b>No Clean</b> <white>» Invincible for <green><time>s", "13"));
        assertEquals(
                "<red><b>Do Not Disturb</b> <white>» Linked to <red>Steve <white>for <red>29s",
                BossBarService.formatDndTitle(
                        "<red><b>Do Not Disturb</b> <white>» Linked to <red><linked> <white>for <red><time>s",
                        "29",
                        "Steve"));
        assertEquals(
                "<red><b>Do Not Disturb</b> <white>» Linked to <red>Team #4 <white>for <red>15s",
                BossBarService.formatDndTitle(
                        "<red><b>Do Not Disturb</b> <white>» Linked to <red><linked> <white>for <red><time>s",
                        "15",
                        "Team #4"));
    }

    @Test
    void scoreboardConfigDoesNotContainNoCleanOrDndLines() {
        ScoreboardConfig.Scoreboard scoreboard = new ScoreboardConfig().getScoreboard();
        assertFalse(scoreboard.getGameFFA().contains("<no_clean>"));
        assertFalse(scoreboard.getGameFFA().contains("<dnd>"));
        assertFalse(scoreboard.getGameTeam().contains("<no_clean>"));
        assertFalse(scoreboard.getGameTeam().contains("<dnd>"));
    }
}
