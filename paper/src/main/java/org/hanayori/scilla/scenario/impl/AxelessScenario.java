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

public class AxelessScenario extends Scenario {

    @Override
    public String getName() {
        return "Axeless";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.IRON_AXE)
                .name("<#74D2ED>" + getName())
                .lore("<gray>Axe cannot be used.")
                .build();
    }

    @EventHandler
    public void handlePlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();

        if (Tag.ITEMS_AXES.isTagged(PlayerUtils.getItemInHand(player).getType())) {
            PlayerUtils.setItemInHand(player, null);
        }

        if (Tag.ITEMS_AXES.isTagged(PlayerUtils.getItemInOffHand(player).getType())) {
            PlayerUtils.setItemInOffHand(player, null);
        }
    }
}
