package org.hanayori.scilla.api;

import org.hanayori.scilla.api.customitem.CustomItem;
import org.hanayori.scilla.api.customitem.ICustomItemRegistry;
import org.jetbrains.annotations.NotNull;

/**
 * Public API for registering and managing custom craftable items in Scilla.
 */
public interface IScillaAPI {

    /**
     * @return the registry for custom craftable items
     */
    @NotNull ICustomItemRegistry getCustomItemRegistry();

    /**
     * Convenience method to register a custom item with Scilla.
     *
     * @param customItem the custom item to register
     */
    default void registerCustomItem(@NotNull CustomItem customItem) {
        getCustomItemRegistry().register(customItem);
    }
}
