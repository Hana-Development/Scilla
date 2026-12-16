package org.hanayori.scilla.scenario.impl;

import org.bukkit.Material;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.scenario.annotations.IncompatibleWith;
import org.bukkit.inventory.ItemStack;

@IncompatibleWith(LoveAtFirstSightScenario.class)
public class RedVsBlueScenario extends Scenario {

    @Override
    public String getName() {
        return "Red vs Blue";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.BLUE_WOOL)
                .name("<#74D2ED>" + getName())
                .lore("<gray>All players will be spit to 2 teams.")
                .build();
    }
}
