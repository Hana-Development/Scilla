package org.hanayori.scilla.utils;

import lombok.RequiredArgsConstructor;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.hanayori.scilla.config.impl.MainConfig;
import org.hanayori.scilla.config.impl.PracticeConfig;

@RequiredArgsConstructor
public enum LocationEx {
    PRACTICE,
    LOBBY;

    private static MainConfig mainConfig;
    private static PracticeConfig practiceConfig;

    public static void init(MainConfig mainConfig, PracticeConfig practiceConfig) {
        LocationEx.mainConfig = mainConfig;
        LocationEx.practiceConfig = practiceConfig;
    }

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
        player.teleport(getLocation());
    }
}
