package org.hanayori.scilla.leaderboard;

import org.bukkit.entity.Display;
import org.hanayori.aster.config.Mapper;
import org.hanayori.aster.config.serializer.PositionSerializer;
import org.hanayori.aster.util.position.Position;
import org.hanayori.scilla.config.impl.LeaderboardConfig;
import org.hanayori.scilla.profile.StatType;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LeaderboardHologramTest {

    @Test
    void buildsOrderedLinesFromCustomConfigTemplate() {
        LeaderboardConfig config = new LeaderboardConfig();
        config.getHologram().setLines(List.of(
                "<gold>=== <leaderboard> ===",
                "<entries>",
                "<gray>Updated every 10m"));
        config.getHologram().setEntryFormat("#<place> <white><head:<player>> <player>: <value>");

        Leaderboard leaderboard = new Leaderboard(StatType.KILLS, "Kills", StatType.KILLS.getData());
        leaderboard.getPlayers().put(2, new LeaderboardPlayer(2, "Bob", "12"));
        leaderboard.getPlayers().put(1, new LeaderboardPlayer(1, "Alice", "25"));

        LeaderboardHologram hologram = new LeaderboardHologram(leaderboard, Position.of("world", 0, 64, 0), config);

        assertEquals(
                List.of(
                        "<gold>=== Kills ===",
                        "#1 <white><head:Alice> Alice: 25",
                        "#2 <white><head:Bob> Bob: 12",
                        "<gray>Updated every 10m"),
                hologram.buildLines());
    }

    @Test
    void handlesNullConfigFieldsAndBlankYamlLines() {
        Leaderboard leaderboard = new Leaderboard(StatType.KILLS, "Kills", StatType.KILLS.getData());
        leaderboard.getPlayers().put(1, new LeaderboardPlayer(1, "Alice", "25"));

        LeaderboardConfig config = new LeaderboardConfig();
        config.getHologram().setLines(Arrays.asList("<aqua><leaderboard>", null, "<entries>"));
        config.getHologram().setEntryFormat(null);

        LeaderboardHologram hologram = new LeaderboardHologram(leaderboard, Position.of("world", 0, 64, 0), config);
        assertEquals(List.of("<aqua>Kills", ""), hologram.buildLines());

        config.getHologram().setLines(null);
        assertEquals(List.of(), hologram.buildLines());

        config.setHologram(null);
        assertEquals(3, hologram.buildLines().size());
    }

    @Test
    void roundTripsConfigSettingsAndHologramLocations() {
        Mapper mapper = new Mapper(List.of(new PositionSerializer()));

        LeaderboardConfig source = new LeaderboardConfig();
        source.getHologram().setBillboard(Display.Billboard.VERTICAL);
        source.getHologram().setViewDistance(64);
        source.getHologram().setTextShadow(true);
        source.getHologram().setSeeThrough(true);
        Position killsPos = Position.of("lobby", 10.5, 70.0, -4.25, 90.0f, 0.0f);
        source.getLocations().put(StatType.KILLS, killsPos);

        Map<String, Object> serialized = mapper.serializeFields(source);

        LeaderboardConfig target = new LeaderboardConfig();
        mapper.populate(target, serialized);

        assertEquals(Display.Billboard.VERTICAL, target.getHologram().getBillboard());
        assertEquals(64, target.getHologram().getViewDistance());
        assertTrue(target.getHologram().isTextShadow());
        assertTrue(target.getHologram().isSeeThrough());
        assertEquals(killsPos, target.getLocations().get(StatType.KILLS));
    }
}
