package org.hanayori.scilla.scenario.impl;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.Utilities;

public class UltraParanoidScenario extends Scenario {

    @Override
    public String getName() {
        return "Ultra Paranoid";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.FIREWORK_ROCKET)
                .name("<#74D2ED>" + getName())
                .lore("<gray>Whenever you mined Diamond Ore or Gold Ore", "<gray>it will send your location to all players.")
                .build();
    }

    @EventHandler
    public void handleBlockBreakEvent(BlockBreakEvent event) {
        Player player = event.getPlayer();
        Block block = event.getBlock();
        Material material = block.getType();
        Location location = block.getLocation();

        if (Tag.DIAMOND_ORES.isTagged(material) || Tag.GOLD_ORES.isTagged(material)) {
            Utilities.broadcast(Message.ULTRA_PARANOID_BROADCAST
                    .replace("<player>", player.getName())
                    .replace("<block>", block.getType().toString())
                    .replace("<x>", String.valueOf(location.getBlockX()))
                    .replace("<y>", String.valueOf(location.getBlockY()))
                    .replace("<z>", String.valueOf(location.getBlockZ())));
        }
    }
}
