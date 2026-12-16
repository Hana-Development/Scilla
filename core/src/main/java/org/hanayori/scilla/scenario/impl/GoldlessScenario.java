package org.hanayori.scilla.scenario.impl;

import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.scenario.annotations.IncompatibleWith;
import org.hanayori.scilla.utils.ItemStackUtils;

import java.util.Collections;
import java.util.List;

@IncompatibleWith(BarebonesScenario.class)
public class GoldlessScenario extends Scenario {

    @Override
    public String getName() {
        return "Goldless";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.GOLD_ORE)
                .name("<#74D2ED>" + getName())
                .lore("<gray>You cannot mined gold ore player", "<gray>will drop 1 gold when they died.")
                .build();
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void handleBlockBreakEvent(BlockBreakEvent event) {
        Block block = event.getBlock();
        if (Tag.GOLD_ORES.isTagged(block.getType())) {
            event.setCancelled(true);
            block.setType(Material.AIR);
        }
    }

    @Override
    public List<ItemStack> getDroppedItems() {
        return Collections.singletonList(ItemStackUtils.of(Material.GOLD_INGOT, 8));
    }
}
