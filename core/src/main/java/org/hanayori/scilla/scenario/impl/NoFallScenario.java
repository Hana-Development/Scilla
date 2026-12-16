package org.hanayori.scilla.scenario.impl;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.scenario.annotations.IncompatibleWith;

@IncompatibleWith(BoneBreakerScenario.class)
public class NoFallScenario extends Scenario {

    @Override
    public String getName() {
        return "No Fall";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.FEATHER)
                .name("<#74D2ED>" + getName())
                .lore("<gray>Fall damage is disabled.")
                .build();
    }

    @EventHandler
    public void handlePlayerFall(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player && event.getCause() == EntityDamageEvent.DamageCause.FALL) {
            event.setCancelled(true);
        }
    }
}
