package org.hanayori.scilla.utils;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.hanayori.aster.component.Inject;
import org.hanayori.aster.schedule.Schedulers;
import org.hanayori.scilla.config.impl.MainConfig;
import org.hanayori.scilla.config.impl.PracticeConfig;

public enum LocationEx {
    PRACTICE,
    LOBBY;

    @Inject
    private static MainConfig mainConfig;
    @Inject
    private static PracticeConfig practiceConfig;

    public Location getLocation() {
        if (practiceConfig == null || mainConfig == null) {
            throw new IllegalStateException("Configs not initialized yet!");
        }

        return switch (this) {
            case PRACTICE -> practiceConfig.getLocation();
            case LOBBY -> mainConfig.getLobbyLocation();
        };
    }

    /** Happens on the player's next tick, so it is safe to call from any thread and inside events. */
    public void teleport(Player player) {
        Location location = getLocation();
        Schedulers.getEntityScheduler(player).run(() -> player.teleportAsync(location));
    }
}
