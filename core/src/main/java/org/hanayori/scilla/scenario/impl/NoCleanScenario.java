package org.hanayori.scilla.scenario.impl;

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
import org.hanayori.scilla.metadata.MetaKey;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.Metadata;
import org.hanayori.scilla.utils.cooldown.PlayerCooldown;

public class NoCleanScenario extends Scenario {

    public static MetaKey<PlayerCooldown> NO_CLEAN_KEY =
            MetaKey.create("scilla:no-clean-key", PlayerCooldown.class);

    private PlayerCooldown noCleanCooldown;

    @Override
    public void onEnable() {
        if (noCleanCooldown == null) {
            noCleanCooldown = new PlayerCooldown(20_000L, player -> {
                player.sendRichMessage(Message.NO_CLEAN_EXPIRED);
                Metadata.provideForPlayer(player).remove(NO_CLEAN_KEY);
            });
        }
    }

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
            if (noCleanCooldown == null) {
                onEnable();
            }
            noCleanCooldown.addCooldown(killer);
            Metadata.provideForPlayer(killer).put(NO_CLEAN_KEY, noCleanCooldown);
            killer.sendRichMessage(Message.NO_CLEAN_APPLIED);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void handlePlayerDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        PlayerCooldown cooldown = Metadata.provideForPlayer(player).getOrNull(NO_CLEAN_KEY);
        if (cooldown != null) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void handlePlayerDamageByPlayer(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player damaged)) return;

        Player damager = resolvePlayerDamager(event.getDamager());
        if (damager == null) return;

        PlayerCooldown damagedCooldown = Metadata.provideForPlayer(damaged).getOrNull(NO_CLEAN_KEY);
        if (damagedCooldown != null) {
            event.setCancelled(true);
            damager.sendRichMessage(Message.NO_CLEAN_PROTECTED);
            return;
        }

        PlayerCooldown damagerCooldown = Metadata.provideForPlayer(damager).getOrNull(NO_CLEAN_KEY);
        if (damagerCooldown != null) {
            damagerCooldown.removeCooldown(damager);
            Metadata.provideForPlayer(damager).remove(NO_CLEAN_KEY);
            damager.sendRichMessage(Message.NO_CLEAN_EXPIRED);
        }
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
