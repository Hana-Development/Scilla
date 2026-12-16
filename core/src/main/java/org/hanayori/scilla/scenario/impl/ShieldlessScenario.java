package org.hanayori.scilla.scenario.impl;

import org.bukkit.Material;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.utils.PlayerUtils;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

public class ShieldlessScenario extends Scenario {

    @Override
    public String getName() {
        return "Shieldless";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.SHIELD)
                .name("<#74D2ED>" + getName())
                .lore("<gray>Shield cannot be used.")
                .build();
    }

    @EventHandler
    public void handlePlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (PlayerUtils.getItemInHand(player).getType() == Material.SHIELD) {
            PlayerUtils.setItemInHand(player, null);
        }

        if (PlayerUtils.getItemInOffHand(player).getType() == Material.SHIELD) {
            PlayerUtils.setItemInOffHand(player, null);
        }
    }
}
