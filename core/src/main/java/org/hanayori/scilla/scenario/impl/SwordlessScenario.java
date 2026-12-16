package org.hanayori.scilla.scenario.impl;

import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.utils.PlayerUtils;

public class SwordlessScenario extends Scenario {

    @Override
    public String getName() {
        return "Swordless";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.WOODEN_SWORD)
                .name("<#74D2ED>" + getName())
                .lore("<gray>Sword cannot be used.")
                .build();
    }

    @EventHandler
    public void handlePlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (Tag.ITEMS_SWORDS.isTagged(PlayerUtils.getItemInHand(player).getType())) {
            PlayerUtils.setItemInHand(player, null);
        }

        if (Tag.ITEMS_SWORDS.isTagged(PlayerUtils.getItemInOffHand(player).getType())) {
            PlayerUtils.setItemInOffHand(player, null);
        }
    }
}
