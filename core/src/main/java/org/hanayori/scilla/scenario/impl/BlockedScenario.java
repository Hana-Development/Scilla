package org.hanayori.scilla.scenario.impl;

import org.hanayori.scilla.utils.Message;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.scenario.Scenario;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class BlockedScenario extends Scenario {

    private final Map<Location, UUID> placedBlocks = new ConcurrentHashMap<>();

    @Override
    public void onDisable() {
        placedBlocks.clear();
    }

    @Override
    public String getName() {
        return "Blocked";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.BRICKS)
                .name("<#74D2ED>" + getName())
                .lore("<gray>You cannot break block that you placed!")
                .build();
    }

    @EventHandler(ignoreCancelled = true)
    public void handleBlockPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        Block block = event.getBlock();

        placedBlocks.put(block.getLocation(), player.getUniqueId());
    }

    @EventHandler(ignoreCancelled = true)
    public void handleBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        Block block = event.getBlock();

        UUID owner = placedBlocks.get(block.getLocation());
        if (owner == null) {
            return;
        }
        if (owner.equals(player.getUniqueId())) {
            event.setCancelled(true);
            player.sendRichMessage(Message.BLOCKED_CANNOT_BREAK);
        } else {
            placedBlocks.remove(block.getLocation());
        }
    }
}
