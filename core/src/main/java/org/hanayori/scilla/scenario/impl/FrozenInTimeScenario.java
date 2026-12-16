package org.hanayori.scilla.scenario.impl;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.EntityType;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.BlockFromToEvent;
import org.bukkit.event.block.LeavesDecayEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.inventory.ItemStack;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.scenario.Scenario;

public class FrozenInTimeScenario extends Scenario {

    @Override
    public String getName() {
        return "Frozen In Time";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.ICE)
                .name("<#74D2ED>" + getName())
                .lore(
                        "<gray>Water and Lava will not flow.",
                        "<gray>Sand and Gravel will not fall from gravity.",
                        "<gray>Leaves will not decay.")
                .build();
    }

    @EventHandler
    public void handleBlockFromTo(BlockFromToEvent event) {
        Block block = event.getBlock();

        if (block.isLiquid()) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void handleLeavesDecay(LeavesDecayEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void handleBlockPhysics(EntityChangeBlockEvent event) {
        if (event.getEntityType() == EntityType.FALLING_BLOCK && event.getTo().isAir()) {
            event.setCancelled(true);
            event.getBlock().getState().update(false, false);
        }
    }
}
