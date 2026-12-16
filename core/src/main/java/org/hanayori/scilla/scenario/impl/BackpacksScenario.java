package org.hanayori.scilla.scenario.impl;

import org.bukkit.Material;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.scenario.Scenario;
import org.bukkit.inventory.ItemStack;

public class BackpacksScenario extends Scenario {

    @Override
    public String getName() {
        return "Backpacks";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.CHEST)
                .name("<#74D2ED>" + getName())
                .lore("<gray>Each team will have a shared extra inventory", "<gray>you can access to it by /bp")
                .build();
    }
}
