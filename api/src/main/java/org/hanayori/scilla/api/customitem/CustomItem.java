package org.hanayori.scilla.api.customitem;

import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.hanayori.scilla.api.IScillaAPI;
import org.hanayori.scilla.api.ScillaAPI;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Base class for custom craftable items in Scilla.
 * <p>
 * Register implementations via {@link IScillaAPI#registerCustomItem(CustomItem)}.
 */
public abstract class CustomItem implements Listener {

    private final Map<UUID, Integer> playerCrafts = new ConcurrentHashMap<>();

    /**
     * @return mutable map of player UUIDs to how many times they have crafted this item
     */
    public @NotNull Map<UUID, Integer> getPlayerCrafts() {
        return this.playerCrafts;
    }

    /**
     * @return the registry responsible for managing Scilla custom items
     * @throws IllegalStateException if Scilla is not currently enabled
     */
    public @NotNull ICustomItemRegistry getCustomItemRegistry() {
        IScillaAPI api = ScillaAPI.getApi();
        if (api == null) {
            throw new IllegalStateException("Scilla API is not enabled");
        }
        return api.getCustomItemRegistry();
    }

    /**
     * Creates the tagged result that every recipe in {@link #getRecipes()} must use.
     * Scilla does not recognize crafts whose result lacks this tag.
     *
     * @return {@link #getItem()} with this custom item's identifying tag applied
     */
    public @NotNull ItemStack createResult() {
        return getCustomItemRegistry().createResult(this);
    }

    /**
     * Checks whether the given item stack corresponds exactly to this custom item.
     *
     * @param item the item stack to evaluate
     * @return {@code true} if the stack represents this custom item
     */
    public boolean isTargetItem(ItemStack item) {
        return getCustomItemRegistry().isTargetCustomItem(item, this);
    }

    /**
     * @return the unique identifier used internally by Scilla for this custom item
     */
    public abstract @NotNull String getId();

    /**
     * @return the display name shown to players in menus and messages
     */
    public abstract @NotNull String getName();

    /**
     * @return the base item that will be tagged and distributed when the craft completes
     */
    public abstract @NotNull ItemStack getItem();

    /**
     * @return the crafting limit applied per player
     */
    public abstract @NotNull CraftLimit getCraftLimit();

    /**
     * Returns the Bukkit recipes for this custom item.
     * <p>
     * Use {@link #createResult()} as the result, and give each recipe its own fixed key, as this method is called
     * repeatedly.
     *
     * @return the list of Bukkit recipes this custom item introduces
     */
    public abstract @NotNull List<Recipe> getRecipes();

    /**
     * @return {@code true} when the crafting result should be removed immediately after crafting
     */
    public boolean isRemoveResult() {
        return false;
    }
}
