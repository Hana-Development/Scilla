package org.hanayori.scilla.game;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.Player;
import org.hanayori.scilla.team.Team;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory, per-game player state. Never persisted; see {@link org.hanayori.scilla.profile.Profile} for saved data.
 */
@Getter
@Setter
public class UHCPlayer {

    private static final Map<UUID, UHCPlayer> PLAYERS = new ConcurrentHashMap<>();

    private volatile Team team;
    private volatile Snapshot snapshot;
    private volatile int gameKills;
    private volatile boolean teamChat;

    public static UHCPlayer of(Player player) {
        return of(player.getUniqueId());
    }

    public static UHCPlayer of(UUID uniqueId) {
        return PLAYERS.computeIfAbsent(uniqueId, k -> new UHCPlayer());
    }

    public static void remove(UUID uniqueId) {
        PLAYERS.remove(uniqueId);
    }
}
