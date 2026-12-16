package org.hanayori.scilla.utils;

import lombok.RequiredArgsConstructor;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.hanayori.scilla.Scilla;
import org.hanayori.scilla.config.impl.MainConfig;
import org.hanayori.scilla.config.impl.PracticeConfig;

@RequiredArgsConstructor
public enum LocationEx {
    PRACTICE,
    LOBBY;

    public Location getLocation() {
        MainConfig mainConfig = Scilla.getService(MainConfig.class);
        PracticeConfig practiceConfig = Scilla.getService(PracticeConfig.class);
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
