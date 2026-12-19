package org.hanayori.scilla.scenario.impl;

import org.hanayori.aster.schedule.Schedulers;
import org.hanayori.scilla.utils.Message;

import org.bukkit.Material;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.scenario.annotations.IncompatibleWith;
import org.bukkit.Location;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;

@IncompatibleWith(BowlessScenario.class)
public class SwitcherooScenario extends Scenario {

    @Override
    public String getName() {
        return "Switcheroo";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.BOW)
                .name("<#74D2ED>" + getName())
                .lore(
                        "<gray>Everytime you shoot an arrow and hit the player",
                        "<gray>you and that player will switch the location.")
                .build();
    }

    @EventHandler(ignoreCancelled = true)
    public void handleBowShot(EntityDamageByEntityEvent event) {
        if (event.getEntity() instanceof Player damaged && event.getDamager() instanceof Arrow shooter) {

            if (!(shooter.getShooter() instanceof Player damager)) return;

            Location damagedLocation = damaged.getLocation().clone();
            Location damagerLocation = damager.getLocation().clone();

            Schedulers.getEntityScheduler(damaged).run(() -> damaged.teleportAsync(damagerLocation));
            Schedulers.getEntityScheduler(damager).run(() -> damager.teleportAsync(damagedLocation));

            damaged.sendRichMessage(Message.SWITCHEROO_SWITCH);
            damager.sendRichMessage(Message.SWITCHEROO_SWITCH);
        }
    }
}
