package org.hanayori.scilla.scenario.impl;

import org.bukkit.Material;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.UHCUtils;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class BlockRushScenario extends Scenario {

    private final Set<Material> minedBlocks = ConcurrentHashMap.newKeySet();

    @Override
    public String getName() {
        return "Block Rush";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.BRICK_STAIRS)
                .name("<#74D2ED>" + getName())
                .lore("<gray>If you are the first person to mined new", "<gray>block you will revived 1 gold ingot.")
                .build();
    }

    @EventHandler(ignoreCancelled = true)
    public void handlePlayerBlockBreak(BlockBreakEvent event) {
        Block block = event.getBlock();
        Material material = block.getType();
        if (minedBlocks.add(material)) {
            Player player = event.getPlayer();

            UHCUtils.dropItem(block.getLocation(), new ItemStack(Material.GOLD_INGOT));
            player.sendRichMessage(
                    Message.BLOCK_RUSH_FIRST.replace("<block>", block.getType().toString()));
        }
    }

    @Override
    public void onDisable() {
        minedBlocks.clear();
    }
}
