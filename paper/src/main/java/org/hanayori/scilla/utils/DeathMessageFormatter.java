package org.hanayori.scilla.utils;

import lombok.experimental.UtilityClass;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.entity.AreaEffectCloud;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.event.entity.EntityDamageByBlockEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;

@UtilityClass
public class DeathMessageFormatter {

    public String formatPlayerDeath(Player player, int victimKills, Player killer, int killerKills) {
        EntityDamageEvent lastDamage = player.getLastDamageCause();
        DamageCause cause = resolveCause(lastDamage);

        String killerName = killer != null ? killer.getName() : null;
        Entity killerEntity = killer == null ? resolveKillerEntity(player, lastDamage) : null;
        String entityName = killerEntity != null ? formatEntityName(killerEntity) : null;
        int distance = computeDistance(player, killer);

        return formatPlayerDeath(cause, player.getName(), victimKills, killerName, killerKills, entityName, distance);
    }

    public String formatPlayerDeath(
            DamageCause cause,
            String victimName,
            int victimKills,
            String killerName,
            int killerKills,
            String entityName,
            int distance) {
        String template = resolveTemplate(cause, killerName != null, entityName != null);
        return applyPlaceholders(template, victimName, victimKills, killerName, killerKills, entityName, distance);
    }

    public String formatCombatLoggerKill(String victimName, int victimKills, String killerName, int killerKills) {
        return applyPlaceholders(
                Message.DEATH_COMBAT_LOGGER_KILL, victimName, victimKills, killerName, killerKills, null, 0);
    }

    public String formatCombatLoggerDeath(String victimName, int victimKills) {
        return applyPlaceholders(Message.DEATH_COMBAT_LOGGER_DEATH, victimName, victimKills, null, 0, null, 0);
    }

    public String formatDisqualify(String victimName, int victimKills) {
        return applyPlaceholders(Message.DEATH_DISQUALIFY, victimName, victimKills, null, 0, null, 0);
    }

    private String resolveTemplate(DamageCause cause, boolean hasKiller, boolean hasEntity) {
        if (hasKiller) {
            return resolvePlayerKillTemplate(cause);
        }
        if (hasEntity) {
            return resolveMobKillTemplate(cause);
        }
        return resolveEnvironmentTemplate(cause);
    }

    private String resolvePlayerKillTemplate(DamageCause cause) {
        if (cause == null) {
            return Message.DEATH_PLAYER_KILL;
        }
        return switch (cause) {
            case PROJECTILE -> Message.DEATH_PLAYER_KILL_PROJECTILE;
            case FALL -> Message.DEATH_PLAYER_KILL_FALL;
            case BLOCK_EXPLOSION, ENTITY_EXPLOSION -> Message.DEATH_PLAYER_KILL_EXPLOSION;
            case MAGIC, POISON, SONIC_BOOM -> Message.DEATH_PLAYER_KILL_MAGIC;
            case VOID -> Message.DEATH_PLAYER_KILL_VOID;
            case LAVA -> Message.DEATH_PLAYER_KILL_LAVA;
            case FIRE, FIRE_TICK -> Message.DEATH_PLAYER_KILL_FIRE;
            case DROWNING -> Message.DEATH_PLAYER_KILL_DROWN;
            default -> Message.DEATH_PLAYER_KILL;
        };
    }

    private String resolveMobKillTemplate(DamageCause cause) {
        if (cause == null) {
            return Message.DEATH_MOB_KILL;
        }
        return switch (cause) {
            case PROJECTILE -> Message.DEATH_MOB_KILL_PROJECTILE;
            case BLOCK_EXPLOSION, ENTITY_EXPLOSION -> Message.DEATH_MOB_KILL_EXPLOSION;
            default -> Message.DEATH_MOB_KILL;
        };
    }

    private String resolveEnvironmentTemplate(DamageCause cause) {
        if (cause == null) {
            return Message.DEATH_UNKNOWN;
        }
        return switch (cause) {
            case FALL -> Message.DEATH_FALL;
            case FIRE, FIRE_TICK -> Message.DEATH_FIRE;
            case LAVA -> Message.DEATH_LAVA;
            case DROWNING -> Message.DEATH_DROWN;
            case SUFFOCATION, CRAMMING -> Message.DEATH_SUFFOCATION;
            case VOID -> Message.DEATH_VOID;
            case BLOCK_EXPLOSION, ENTITY_EXPLOSION -> Message.DEATH_EXPLOSION;
            case CONTACT -> Message.DEATH_CACTUS;
            case STARVATION -> Message.DEATH_STARVATION;
            case MAGIC, POISON, SONIC_BOOM -> Message.DEATH_MAGIC;
            case WITHER -> Message.DEATH_WITHER;
            case LIGHTNING -> Message.DEATH_LIGHTNING;
            case FALLING_BLOCK -> Message.DEATH_FALLING_BLOCK;
            case FLY_INTO_WALL -> Message.DEATH_FLY_INTO_WALL;
            case FREEZE -> Message.DEATH_FREEZE;
            case WORLD_BORDER -> Message.DEATH_BORDER;
            default -> Message.DEATH_UNKNOWN;
        };
    }

    DamageCause resolveCause(EntityDamageEvent lastDamage) {
        if (lastDamage == null) {
            return null;
        }
        if (lastDamage.getCause() == DamageCause.CONTACT
                && lastDamage instanceof EntityDamageByBlockEvent byBlock
                && byBlock.getDamager() != null) {
            return switch (byBlock.getDamager().getType()) {
                case MAGMA_BLOCK, CAMPFIRE, SOUL_CAMPFIRE -> DamageCause.FIRE;
                default -> DamageCause.CONTACT;
            };
        }
        return lastDamage.getCause();
    }

    Entity resolveKillerEntity(Player victim, EntityDamageEvent lastDamage) {
        if (!(lastDamage instanceof EntityDamageByEntityEvent byEntity)) {
            return null;
        }

        Entity damager = byEntity.getDamager();
        switch (damager) {
            case Projectile projectile when projectile.getShooter() instanceof Entity shooter -> damager = shooter;
            case TNTPrimed tnt when tnt.getSource() instanceof Entity source -> damager = source;
            case AreaEffectCloud cloud -> damager = cloud.getSource() instanceof Entity source ? source : null;
            default -> {}
        }

        if (damager == null || damager.getUniqueId().equals(victim.getUniqueId()) || damager instanceof Player) {
            return null;
        }
        return damager;
    }

    String formatEntityName(Entity damager) {
        Component customName = damager.customName();
        if (customName != null) {
            String plain = PlainTextComponentSerializer.plainText().serialize(customName);
            if (!plain.isBlank()) {
                return MiniMessage.miniMessage().escapeTags(plain);
            }
        }
        return Utilities.getFormattedName(damager.getType().name());
    }

    private int computeDistance(Player victim, Player killer) {
        if (killer == null || !victim.getWorld().equals(killer.getWorld())) {
            return 0;
        }
        return (int) Math.round(victim.getLocation().distance(killer.getLocation()));
    }

    private String applyPlaceholders(
            String template,
            String victimName,
            int victimKills,
            String killerName,
            int killerKills,
            String entityName,
            int distance) {
        if (template == null) {
            return "";
        }
        String result = template
                .replace("<player>", victimName != null ? victimName : "")
                .replace("<player_kills>", String.valueOf(victimKills))
                .replace("<distance>", String.valueOf(distance));
        if (killerName != null) {
            result = result
                    .replace("<killer>", killerName)
                    .replace("<killer_kills>", String.valueOf(killerKills));
        }
        if (entityName != null) {
            result = result.replace("<entity>", entityName);
        }
        return result;
    }
}
