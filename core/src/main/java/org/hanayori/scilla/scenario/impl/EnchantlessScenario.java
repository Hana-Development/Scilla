package org.hanayori.scilla.scenario.impl;

import org.hanayori.scilla.utils.Message;

import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.scenario.Scenario;

public class EnchantlessScenario extends Scenario {

    @Override
    public String getName() {
        return "Enchantless";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.ENCHANTING_TABLE)
                .name("<#74D2ED>" + getName())
                .lore("<gray>Enchantment Table and Anvil are disabled!")
                .build();
    }

    @EventHandler
    public void handlePlayerInteract(PlayerInteractEvent event) {
        Action action = event.getAction();
        Player player = event.getPlayer();

        if (action == Action.RIGHT_CLICK_BLOCK) {
            Block block = event.getClickedBlock();
            if (block == null) return;

            if (Tag.ANVIL.isTagged(block.getType()) || block.getType() == Material.ENCHANTING_TABLE) {
                event.setCancelled(true);
                player.sendRichMessage(Message.ENCHANTLESS_BLOCKED);
            }
        }
    }
}
