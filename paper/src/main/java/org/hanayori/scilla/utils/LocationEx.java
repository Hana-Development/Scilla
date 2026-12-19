package org.hanayori.scilla.utils;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.hanayori.aster.component.Inject;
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

    public void teleport(Player player) {
        PlayerUtils.teleport(player, getLocation());
    }
}
