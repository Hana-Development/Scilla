package org.hanayori.scilla.scenario.impl;

import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.scenario.Scenario;

public class BloodDiamondsScenario extends Scenario {

    @Override
    public String getName() {
        return "Blood Diamonds";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.REDSTONE)
                .name("<#74D2ED>" + getName())
                .lore("<gray>You will take 1 damage when mined diamond ore.")
                .build();
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void handleBlockBreakEvent(BlockBreakEvent event) {
        Player player = event.getPlayer();
        Block block = event.getBlock();

        if (Tag.DIAMOND_ORES.isTagged(block.getType())) {
            player.damage(1);
        }
    }
}
