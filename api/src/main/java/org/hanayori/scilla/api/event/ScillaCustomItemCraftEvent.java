package org.hanayori.scilla.api.event;

import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.inventory.ItemStack;
import org.hanayori.scilla.api.customitem.CustomItem;
import org.jetbrains.annotations.NotNull;

/**
 * Called when a player crafts a registered {@link CustomItem}.
 */
public class ScillaCustomItemCraftEvent extends Event implements Cancellable {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private final Player player;
    private CustomItem craft;
    private ItemStack result;
    private boolean cancelled;

    public ScillaCustomItemCraftEvent(
            @NotNull Player player, @NotNull CustomItem craft, @NotNull ItemStack result, boolean cancelled) {
        this.player = player;
        this.craft = craft;
        this.result = result;
        this.cancelled = cancelled;
    }

    /**
     * @return the player crafting the custom item
     */
    public @NotNull Player getPlayer() {
        return this.player;
    }

    /**
     * @return the custom item definition being crafted
     */
    public @NotNull CustomItem getCraft() {
        return this.craft;
    }

    public void setCraft(@NotNull CustomItem craft) {
        this.craft = craft;
    }

    /**
     * @return the resulting item stack given to the player
     */
    public @NotNull ItemStack getResult() {
        return this.result;
    }

    public void setResult(@NotNull ItemStack result) {
        this.result = result;
    }

    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }

    @Override
    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }

    @Override
    public @NotNull HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    public static @NotNull HandlerList getHandlerList() {
        return HANDLER_LIST;
    }
}
