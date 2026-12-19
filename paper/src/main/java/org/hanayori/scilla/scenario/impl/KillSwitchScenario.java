package org.hanayori.scilla.scenario.impl;

import org.bukkit.Material;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.scenario.Scenario;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;

public class KillSwitchScenario extends Scenario {

    @Override
    public String getName() {
        return "Kill Switch";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.STONE_SWORD)
                .name("<#74D2ED>" + getName())
                .lore("<gray>Everytime you get a kill your inventory", "<gray>will switched with victim's inventory")
                .build();
    }

    @EventHandler
    public void handlePlayerDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();

        if (victim.getKiller() != null) {
            Player killer = victim.getKiller();

            event.setKeepInventory(true);
            event.getDrops().clear();
            killer.getInventory().setArmorContents(victim.getInventory().getArmorContents());
            killer.getInventory().setContents(victim.getInventory().getContents());
        }
    }
}
