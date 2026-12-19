package org.hanayori.scilla.scenario.impl;

import org.bukkit.Material;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.utils.ItemStackUtils;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.List;

public class BleedingSweetsScenario extends Scenario {

    @Override
    public String getName() {
        return "Bleeding Sweets";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.DIAMOND)
                .name("<#74D2ED>" + getName())
                .lore("<gray>Whenever a player dies, they will drop a diamond,", "<gray>5 gold, 1 string, 16 arrows.")
                .build();
    }

    @Override
    public List<ItemStack> getDroppedItems() {
        return Arrays.asList(
                ItemStackUtils.of(Material.DIAMOND),
                ItemStackUtils.of(Material.GOLD_INGOT, 5),
                ItemStackUtils.of(Material.ARROW, 16),
                ItemStackUtils.of(Material.STRING));
    }
}
