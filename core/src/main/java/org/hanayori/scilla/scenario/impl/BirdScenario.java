package org.hanayori.scilla.scenario.impl;

import org.bukkit.Material;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.api.event.ScillaPlayerScatterEvent;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.utils.ItemStackUtils;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.inventory.ItemStack;

public class BirdScenario extends Scenario {

    @Override
    public String getName() {
        return "Bird";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.ELYTRA)
                .name("<#74D2ED>" + getName())
                .lore("<gray>Everyone get the elytra at start!")
                .build();
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void handleScatter(ScillaPlayerScatterEvent event) {
        Player player = event.getPlayer();
        player.getInventory().addItem(ItemStackUtils.of(Material.ELYTRA));
    }
}
