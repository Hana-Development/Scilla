package org.hanayori.scilla.scenario;

import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.List;

/**
 * Base class for UHC gameplay scenarios.
 * <p>
 * Subclasses act as Bukkit {@link Listener}s that are automatically registered when enabled
 * and unregistered when disabled.
 */
public abstract class Scenario implements Listener {

    private boolean enabled;

    /**
     * @return {@code true} if this scenario is currently enabled
     */
    public boolean isEnabled() {
        return this.enabled;
    }

    /**
     * Sets the enabled state flag of this scenario.
     *
     * @param enabled the new enabled state
     */
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * @return the display name of this scenario
     */
    public abstract @NotNull String getName();

    /**
     * @return the icon displayed for this scenario in menus
     */
    public abstract @NotNull ItemStack getIcon();

    /**
     * @return {@code true} if this scenario should be registered during automatic discovery
     */
    public boolean shouldRegister() {
        return true;
    }

    /**
     * Called when this scenario is enabled.
     */
    public void onEnable() {
    }

    /**
     * Called when this scenario is disabled.
     */
    public void onDisable() {
    }

    /**
     * @return extra items to drop when a player dies while this scenario is enabled
     */
    public @NotNull List<ItemStack> getDroppedItems() {
        return Collections.emptyList();
    }

    /**
     * Checks whether this scenario is an instance of the exact given scenario class.
     *
     * @param clazz the scenario class to compare against
     * @return {@code true} if {@code this.getClass().equals(clazz)}
     */
    public boolean equals(Class<? extends Scenario> clazz) {
        return this.getClass().equals(clazz);
    }
}
