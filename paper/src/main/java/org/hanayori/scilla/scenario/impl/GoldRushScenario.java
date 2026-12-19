package org.hanayori.scilla.scenario.impl;

import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.scenario.annotations.IncompatibleWith;

@IncompatibleWith(CustomCraftScenario.class)
public class GoldRushScenario extends Scenario {

    @Override
    public String getName() {
        return "Gold Rush";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.GOLD_INGOT)
                .name("<#74D2ED>" + getName())
                .lore("<gray>Leather and Iron armor cannot be craft.")
                .build();
    }

    @EventHandler
    public void handlePlayerCraft(PrepareItemCraftEvent event) {
        Recipe recipe = event.getRecipe();
        if (recipe == null) return;

        switch (recipe.getResult().getType()) {
            case LEATHER_HELMET,
                    LEATHER_CHESTPLATE,
                    LEATHER_LEGGINGS,
                    LEATHER_BOOTS,
                    IRON_HELMET,
                    IRON_CHESTPLATE,
                    IRON_LEGGINGS,
                    IRON_BOOTS -> event.getInventory().setResult(new ItemStack(Material.AIR));
            default -> {}
        }
    }
}
