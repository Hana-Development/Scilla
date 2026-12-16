package org.hanayori.scilla.scenario.impl;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.utils.PlayerUtils;

public class CupidScenario extends Scenario {

    @Override
    public String getName() {
        return "Cupid";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.BOW)
                .name("<#74D2ED>" + getName())
                .lore("<gray>Every time you shoot and hit a player with your", "<gray>bow, you gain 1% of your health back.")
                .build();
    }

    @EventHandler
    public void handlePlayerBow(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player)) return;
        if (event.getCause() != EntityDamageEvent.DamageCause.PROJECTILE) return;
        if (!(event.getDamager() instanceof Projectile projectile)
                || !(projectile.getShooter() instanceof Player shooter)) {
            return;
        }

        double maxHealth = PlayerUtils.getMaxHealth(shooter);
        double heal = maxHealth * 0.1;
        if (shooter.getHealth() < maxHealth) {
            shooter.setHealth(Math.min(shooter.getHealth() + heal, maxHealth));
        }
    }
}
