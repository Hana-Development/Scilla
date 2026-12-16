package org.hanayori.scilla.scenario.impl;

import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.event.EventHandler;
import org.bukkit.event.enchantment.EnchantItemEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.ItemStack;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.scenario.annotations.IncompatibleWith;

@IncompatibleWith({FirelessScenario.class, PyroScenario.class})
public class ColdWeaponScenario extends Scenario {

    @Override
    public String getName() {
        return "Cold Weapon";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.PACKED_ICE)
                .name("<#74D2ED>" + getName())
                .lore(
                        "<gray>Flame and Fire Aspect got removed from Enchanting pool",
                        "<gray>also you cannot apply Flame or Fire Aspect in Anvil.")
                .build();
    }

    @EventHandler(ignoreCancelled = true)
    public void handleEnchantItem(EnchantItemEvent event) {
        event.getEnchantsToAdd().remove(Enchantment.FLAME);
        event.getEnchantsToAdd().remove(Enchantment.FIRE_ASPECT);
    }

    @EventHandler(ignoreCancelled = true)
    public void handleAnvilClick(InventoryClickEvent event) {
        if (event.getInventory().getType() == InventoryType.ANVIL) {
            ItemStack item = event.getCurrentItem();
            if (item != null && item.getType() == Material.ENCHANTED_BOOK) {
                if (item.getEnchantments().containsKey(Enchantment.FLAME)
                        || item.getEnchantments().containsKey(Enchantment.FIRE_ASPECT)) {
                    event.setCancelled(true);
                }
            }
        }
    }
}
