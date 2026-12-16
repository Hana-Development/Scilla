package org.hanayori.scilla.api.event;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

/**
 * Called at each elapsed minute of an active UHC game.
 */
public class ScillaMinuteEvent extends Event {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private final int minutes;

    public ScillaMinuteEvent(int minutes) {
        this.minutes = minutes;
    }

    /**
     * @return the number of elapsed minutes since the game started
     */
    public int getMinutes() {
        return this.minutes;
    }

    @Override
    public @NotNull HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    public static @NotNull HandlerList getHandlerList() {
        return HANDLER_LIST;
    }
}
