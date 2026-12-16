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

import java.util.Arrays;
import java.util.List;

@IncompatibleWith({GoldlessScenario.class, DiamondlessScenario.class, CustomCraftScenario.class})
public class BarebonesScenario extends Scenario {

    @Override
    public String getName() {
        return "Barebones";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.BONE)
                .name("<#74D2ED>" + getName())
                .lore(
                        "<gray>You are not able to mined Diamond Ore or Gold Ore!",
                        "<gray>If you kill a player, they will drop 1 diamond,",
                        "<gray>a golden apple, 2 string and 32 arrows.")
                .build();
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void handleBlockBreakEvent(BlockBreakEvent event) {
        Block block = event.getBlock();
        Material material = block.getType();

        if (Tag.DIAMOND_ORES.isTagged(material) || Tag.GOLD_ORES.isTagged(material)) {
            event.setCancelled(true);
            block.setType(Material.AIR);
        }
    }

    @Override
    public List<ItemStack> getDroppedItems() {
        return Arrays.asList(
                ItemStackUtils.of(Material.DIAMOND),
                ItemStackUtils.of(Material.GOLDEN_APPLE),
                ItemStackUtils.of(Material.ARROW, 32),
                ItemStackUtils.of(Material.STRING, 2));
    }
}
