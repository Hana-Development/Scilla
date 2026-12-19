package org.hanayori.scilla.scenario.impl;

import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.LeavesDecayEvent;
import org.bukkit.inventory.ItemStack;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.utils.UHCUtils;

import java.util.concurrent.ThreadLocalRandom;

public class LuckyLeavesScenario extends Scenario {

    @Override
    public String getName() {
        return "Lucky Leaves";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.OAK_LEAVES)
                .name("<#74D2ED>" + getName())
                .lore("<gray>Leaves have a chance to drop a Golden Apple")
                .build();
    }

    @EventHandler
    public void onLeavesDecay(LeavesDecayEvent event) {
        if (event.isCancelled()) return;

        Block block = event.getBlock();
        if (!Tag.LEAVES.isTagged(block.getType())) return;

        int random = ThreadLocalRandom.current().nextInt(1000);
        if (random < 5) {
            UHCUtils.dropItem(block.getLocation(), new ItemStack(Material.GOLDEN_APPLE));
        }
    }
}
