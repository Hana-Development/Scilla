package org.hanayori.scilla.scenario.impl;

import lombok.Getter;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.cooldown.PlayerCooldown;

public class NoCleanScenario extends Scenario {

    @Getter
    private final PlayerCooldown noCleanCooldown =
            new PlayerCooldown(20_000L, player -> player.sendRichMessage(Message.NO_CLEAN_EXPIRED));

    @Override
    public String getName() {
        return "No Clean";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.DIAMOND_SWORD)
                .name("<#74D2ED>" + getName())
                .lore("<gray>When you get a kill you will take no damage for 20 seconds.")
                .build();
    }

    @EventHandler
    public void handlePlayerDeath(PlayerDeathEvent event) {
        Player killer = event.getEntity().getKiller();
        if (killer != null) {
            noCleanCooldown.addCooldown(killer);
            killer.sendRichMessage(Message.NO_CLEAN_APPLIED);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void handlePlayerDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        if (isProtected(player)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void handlePlayerDamageByPlayer(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player damaged)) return;

        Player damager = resolvePlayerDamager(event.getDamager());
        if (damager == null) return;

        if (isProtected(damaged)) {
            event.setCancelled(true);
            damager.sendRichMessage(Message.NO_CLEAN_PROTECTED);
            return;
        }

        if (isProtected(damager)) {
            noCleanCooldown.removeCooldown(damager);
            damager.sendRichMessage(Message.NO_CLEAN_EXPIRED);
        }
    }

    private boolean isProtected(Player player) {
        return noCleanCooldown.isCooldown(player);
    }

    private Player resolvePlayerDamager(Entity entity) {
        if (entity instanceof Player player) {
            return player;
        }
        if (entity instanceof Projectile projectile && projectile.getShooter() instanceof Player shooter) {
            return shooter;
        }
        return null;
    }
}
