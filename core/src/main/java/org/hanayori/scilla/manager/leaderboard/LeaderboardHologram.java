package org.hanayori.scilla.manager.leaderboard;

import lombok.Getter;
import org.bukkit.Location;
import org.hanayori.aster.hologram.Hologram;
import org.hanayori.aster.util.position.Position;

import java.util.ArrayList;
import java.util.List;

@Getter
public class LeaderboardHologram {

    private final Leaderboard leaderboard;

    private Position position;
    private Hologram hologram;

    public LeaderboardHologram(Leaderboard leaderboard, Position position) {
        this.leaderboard = leaderboard;
        this.position = position;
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

        List<String> lines = new ArrayList<>();
        lines.add("<aqua>" + leaderboard.getDisplayName());
        lines.add("");
        leaderboard.getPlayers().forEach((place, player) -> {
            lines.add("<blue>" + place + " <yellow>" + player.getName() + "<gray> - <aqua>" + player.getValue());
        });

        this.hologram = Hologram.text(location, lines).spawn();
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
