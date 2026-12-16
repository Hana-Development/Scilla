package org.hanayori.scilla.scenario.impl;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.scenario.annotations.IncompatibleWith;

@IncompatibleWith({PyroScenario.class, ColdWeaponScenario.class})
public class FirelessScenario extends Scenario {

    @Override
    public String getName() {
        return "Fireless";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.FLINT_AND_STEEL)
                .name("<#74D2ED>" + getName())
                .lore("<gray>You talk zero damage from fire.")
                .build();
    }

    @EventHandler
    public void handleEntityDamageEvent(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player)) return;

        EntityDamageEvent.DamageCause cause = event.getCause();
        if (cause == EntityDamageEvent.DamageCause.FIRE
                || cause == EntityDamageEvent.DamageCause.FIRE_TICK
                || cause == EntityDamageEvent.DamageCause.LAVA) {
            event.setCancelled(true);
        }
    }
}
