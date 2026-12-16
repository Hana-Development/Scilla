package org.hanayori.scilla.api.event;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.UUID;

/**
 * Called when one or more players win the UHC game.
 */
public class ScillaGameWinEvent extends Event {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private final List<UUID> winners;

    public ScillaGameWinEvent(@NotNull List<UUID> winners) {
        this.winners = List.copyOf(winners);
    }

    /**
     * @return an unmodifiable list of winning player UUIDs
     */
    public @NotNull List<UUID> getWinners() {
        return this.winners;
    }

    @Override
    public @NotNull HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    public static @NotNull HandlerList getHandlerList() {
        return HANDLER_LIST;
    }
}
