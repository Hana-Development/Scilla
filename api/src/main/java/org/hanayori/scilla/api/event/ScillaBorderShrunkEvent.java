package org.hanayori.scilla.api.event;

import org.bukkit.World;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

/**
 * Called whenever the UHC border shrinks to a new size.
 */
public class ScillaBorderShrunkEvent extends Event {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private final int size;
    private final World world;

    public ScillaBorderShrunkEvent(int size, @NotNull World world) {
        this.size = size;
        this.world = world;
    }

    /**
     * @return the new border radius in blocks
     */
    public int getSize() {
        return this.size;
    }

    /**
     * @return the world whose border shrunk
     */
    public @NotNull World getWorld() {
        return this.world;
    }

    @Override
    public @NotNull HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    public static @NotNull HandlerList getHandlerList() {
        return HANDLER_LIST;
    }
}
