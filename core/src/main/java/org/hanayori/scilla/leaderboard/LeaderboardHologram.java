package org.hanayori.scilla.leaderboard;

import lombok.Getter;
import org.bukkit.Location;
import org.hanayori.aster.hologram.Hologram;
import org.hanayori.aster.util.position.Position;
import org.hanayori.scilla.config.impl.LeaderboardConfig;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Getter
public class LeaderboardHologram {

    private final Leaderboard leaderboard;
    private final LeaderboardConfig leaderboardConfig;

    private Position position;
    private Hologram hologram;

    public LeaderboardHologram(Leaderboard leaderboard, Position position, LeaderboardConfig leaderboardConfig) {
        this.leaderboard = leaderboard;
        this.position = position;
        this.leaderboardConfig = leaderboardConfig;
    }

    public void spawn() {
        remove();

        if (position == null) {
            return;
        }
        Location location = position.toLocation().orElse(null);
        if (location == null) {
            return;
        }

        LeaderboardConfig.HologramSettings settings = settings();
        Hologram created = Hologram.text(location, buildLines())
                .setViewDistance(settings.getViewDistance())
                .setTextShadow(settings.isTextShadow())
                .setSeeThrough(settings.isSeeThrough());
        if (settings.getBillboard() != null) {
            created.setBillboard(settings.getBillboard());
        }
        this.hologram = created.spawn();
    }

    List<String> buildLines() {
        LeaderboardConfig.HologramSettings settings = settings();
        List<String> template = settings.getLines();
        if (template == null) {
            return List.of();
        }
        String entryFormat = settings.getEntryFormat();
        List<String> lines = new ArrayList<>();

        for (String line : template) {
            if (line == null) {
                lines.add("");
            } else if (line.equals("<entries>")) {
                if (entryFormat == null) {
                    continue;
                }
                leaderboard.getPlayers().entrySet().stream()
                        .sorted(Map.Entry.comparingByKey())
                        .forEach(entry -> {
                            LeaderboardPlayer player = entry.getValue();
                            String name = player.getName() != null ? player.getName() : "Unknown";
                            lines.add(entryFormat
                                    .replace("<place>", String.valueOf(entry.getKey()))
                                    .replace("<player>", name)
                                    .replace("<value>", player.getValue()));
                        });
            } else {
                lines.add(line.replace("<leaderboard>", leaderboard.getDisplayName()));
            }
        }
        return lines;
    }

    private LeaderboardConfig.HologramSettings settings() {
        LeaderboardConfig.HologramSettings settings = leaderboardConfig.getHologram();
        return settings != null ? settings : new LeaderboardConfig.HologramSettings();
    }

    public void remove() {
        if (this.hologram != null) {
            this.hologram.remove();
            this.hologram = null;
        }
    }

    public void move(Location location) {
        if (hologram == null) {
            throw new NullPointerException(leaderboard.getStatType().getData() + " hologram doesn't exist");
        }

        position = Position.of(location);
        hologram.remove();
        spawn();
    }
}
