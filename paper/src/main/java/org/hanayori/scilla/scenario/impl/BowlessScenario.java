package org.hanayori.scilla.scenario.impl;

import org.bukkit.Material;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.scenario.annotations.IncompatibleWith;
import org.hanayori.scilla.utils.PlayerUtils;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

@IncompatibleWith(SwitcherooScenario.class)
public class BowlessScenario extends Scenario {

    @Override
    public String getName() {
        return "Bowless";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.BOW)
                .name("<#74D2ED>" + getName())
                .lore("<gray>Bow cannot be used.")
                .build();
    }

    @EventHandler
    public void handlePlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (PlayerUtils.getItemInHand(player).getType() == Material.BOW) {
            PlayerUtils.setItemInHand(player, null);
        }

        if (PlayerUtils.getItemInOffHand(player).getType() == Material.BOW) {
            PlayerUtils.setItemInOffHand(player, null);
        }
    }
}
