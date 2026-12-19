package org.hanayori.scilla.scenario.impl;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.scenario.annotations.IncompatibleWith;

@IncompatibleWith(NoFallScenario.class)
public class BoneBreakerScenario extends Scenario {

    @Override
    public String getName() {
        return "Bone Breaker";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.BONE)
                .name("<#74D2ED>" + getName())
                .lore("<gray>If a player takes Fall Damage, they", "<gray>receive a Slowness IV effect for 30 seconds.")
                .build();
    }

    @EventHandler
    public void onPlayerDamage(EntityDamageEvent event) {
        if (event.isCancelled()) return;
        if (!(event.getEntity() instanceof Player player)) return;

        if (event.getCause() == EntityDamageEvent.DamageCause.FALL) {
            double damage = event.getFinalDamage();
            int durationTicks = (int) (damage * 2 * 20);
            player.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, durationTicks, 0));
        }
    }
}
