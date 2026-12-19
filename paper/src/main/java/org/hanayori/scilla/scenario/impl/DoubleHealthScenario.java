package org.hanayori.scilla.scenario.impl;

import org.bukkit.Material;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.api.event.ScillaPlayerScatterEvent;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.utils.PlayerUtils;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.inventory.ItemStack;

public class DoubleHealthScenario extends Scenario {

    @Override
    public String getName() {
        return "Double Health";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.GOLDEN_APPLE)
                .name("<#74D2ED>" + getName())
                .lore("<gray>Everyone will start with 20 hearts!")
                .build();
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void handleScatter(ScillaPlayerScatterEvent event) {
        Player player = event.getPlayer();

        PlayerUtils.setMaxHealth(player, PlayerUtils.getMaxHealth(player) + 20);
        PlayerUtils.healPlayer(player);
    }
}
