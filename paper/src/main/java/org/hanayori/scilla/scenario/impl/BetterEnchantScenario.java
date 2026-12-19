package org.hanayori.scilla.scenario.impl;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.PlayerUtils;

public class BetterEnchantScenario extends Scenario {

    @Override
    public String getName() {
        return "Better Enchant";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.ENCHANTED_BOOK)
                .name("<#74D2ED>" + getName())
                .lore(
                        "<gray>When you left-click the enchanting table",
                        "<gray>while holding enchanted book the enchant will",
                        "<gray>be removed from the book!")
                .build();
    }

    @EventHandler
    public void handleInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.LEFT_CLICK_BLOCK) return;

        Block block = event.getClickedBlock();
        if (block == null || block.getType() != Material.ENCHANTING_TABLE) return;

        Player player = event.getPlayer();
        ItemStack item = PlayerUtils.getItemInHand(player);
        if (item != null && item.getType() == Material.ENCHANTED_BOOK) {
            PlayerUtils.setItemInHand(player, new ItemStack(Material.BOOK));
            player.sendRichMessage(Message.BETTER_ENCHANT_USED);
        }
    }
}
