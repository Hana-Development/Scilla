package org.hanayori.scilla.scenario.impl;

import org.bukkit.Material;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.scenario.Scenario;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerExpChangeEvent;
import org.bukkit.inventory.ItemStack;

public class DoubleExpScenario extends Scenario {

    @Override
    public String getName() {
        return "Double Exp";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.EXPERIENCE_BOTTLE)
                .name("<#74D2ED>" + getName())
                .lore("<gray>The experience you get from everything is doubled.")
                .build();
    }

    @EventHandler
    public void handlePlayerExpChange(PlayerExpChangeEvent event) {
        int amount = event.getAmount();
        if (amount > 0) {
            event.setAmount(amount * 2);
        }
    }
}
