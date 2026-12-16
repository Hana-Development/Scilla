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

import java.util.Collections;
import java.util.List;

@IncompatibleWith(BarebonesScenario.class)
public class DiamondlessScenario extends Scenario {

    @Override
    public String getName() {
        return "Diamondless";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.DIAMOND)
                .name("<#74D2ED>" + getName())
                .lore("<gray>You cannot mined diamond ore player", "<gray>will drop 1 diamond when they died.")
                .build();
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void handleBlockBreakEvent(BlockBreakEvent event) {
        Block block = event.getBlock();
        if (Tag.DIAMOND_ORES.isTagged(block.getType())) {
            event.setCancelled(true);
            block.setType(Material.AIR);
        }
    }

    @Override
    public List<ItemStack> getDroppedItems() {
        return Collections.singletonList(new ItemStack(Material.DIAMOND));
    }
}
