package org.hanayori.scilla.api.event;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

/**
 * Called when a player is scattered into the UHC world.
 */
public class ScillaPlayerScatterEvent extends Event {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private final Player player;
    private final boolean inGame;

    public ScillaPlayerScatterEvent(@NotNull Player player, boolean inGame) {
        this.player = player;
        this.inGame = inGame;
    }

    /**
     * @return the player who was scattered
     */
    public @NotNull Player getPlayer() {
        return this.player;
    }

    /**
     * @return {@code true} if the player was scattered while the game is already running (e.g. late scatter)
     */
    public boolean isInGame() {
        return this.inGame;
    }

    @Override
    public @NotNull HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    public static @NotNull HandlerList getHandlerList() {
        return HANDLER_LIST;
    }
}
