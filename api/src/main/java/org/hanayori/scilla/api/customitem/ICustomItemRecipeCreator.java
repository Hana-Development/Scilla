package org.hanayori.scilla.api.customitem;

import org.bukkit.inventory.Recipe;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

/**
 * Helper for creating Bukkit shaped and shapeless recipes for a {@link CustomItem}.
 */
public interface ICustomItemRecipeCreator {

    /**
     * Builds a shaped recipe for the associated custom item.
     *
     * @param shape       the shaped recipe configuration
     * @param ingredients the ingredient mapping
     * @return the resulting shaped recipe
     */
    @NotNull Recipe createShaped(@NotNull String shape, @NotNull Map<Character, Object> ingredients);

    /**
     * Builds a shapeless recipe for the associated custom item.
     *
     * @param ingredients the ingredient mapping
     * @return the resulting shapeless recipe
     */
    @NotNull Recipe createShapeless(@NotNull Map<Object, Integer> ingredients);
}
