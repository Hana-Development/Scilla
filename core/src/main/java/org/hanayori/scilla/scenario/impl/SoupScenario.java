package org.hanayori.scilla.scenario.impl;

import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.utils.PlayerUtils;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

public class SoupScenario extends Scenario {

    @Override
    public String getName() {
        return "Soup";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.MUSHROOM_STEW)
                .name("<#74D2ED>" + getName())
                .lore("<gray>Right-click at soup will heal you for 3.5 hearts.")
                .build();
    }

    @EventHandler
    public void handlePlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();

        if (event.getAction().toString().startsWith("RIGHT_")
                && PlayerUtils.getItemInHand(player).getType() == Material.MUSHROOM_STEW) {
            double health = player.getHealth();
            double maxHealth = PlayerUtils.getMaxHealth(player);

            if (health >= maxHealth) return;

            Material bowl = Material.BOWL;
            if (bowl == null) return;

            player.setHealth(Math.min(maxHealth, health + 7));
            PlayerUtils.setItemInHand(player, PlayerUtils.getItemInHand(player).withType(bowl));
        }
    }
}
