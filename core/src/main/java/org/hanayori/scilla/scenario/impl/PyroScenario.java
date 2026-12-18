package org.hanayori.scilla.scenario.impl;

import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.api.event.ScillaPlayerScatterEvent;
import org.hanayori.scilla.scenario.Scenario;

public class PyroScenario extends Scenario {

    @Override
    public String getName() {
        return "Pyro";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.FIRE_CHARGE)
                .name("<#74D2ED>" + getName())
                .lore("<gray>Player start with Fire Aspect and Flame book.")
                .build();
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void handlePlayerScatter(ScillaPlayerScatterEvent event) {
        Player player = event.getPlayer();

        player.give(createEnchantedBook(Enchantment.FIRE_ASPECT, 1), createEnchantedBook(Enchantment.FLAME, 1));
    }

    private ItemStack createEnchantedBook(Enchantment enchantment, int level) {
        return ItemBuilder.of(Material.ENCHANTED_BOOK)
                .editItemMeta(EnchantmentStorageMeta.class, meta -> meta.addStoredEnchant(enchantment, level, true))
                .build();
    }
}
