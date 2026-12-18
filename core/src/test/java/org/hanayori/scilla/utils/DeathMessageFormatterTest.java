package org.hanayori.scilla.utils;

import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.damage.DamageSource;
import org.bukkit.entity.AreaEffectCloud;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.entity.EntityDamageByBlockEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.hanayori.scilla.config.impl.MainConfig;
import org.hanayori.scilla.config.impl.MessageConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DeathMessageFormatterTest {

    @BeforeEach
    void setUp() {
        Message.init(new MessageConfig(), (MainConfig) null);
    }

    @Test
    void formatsPlayerKillsByCause() {
        String melee = DeathMessageFormatter.formatPlayerDeath(
                DamageCause.ENTITY_ATTACK, "Alice", 2, "Bob", 5, null, 3);
        assertTrue(melee.startsWith(new MessageConfig().getPrefix() + " "));
        assertTrue(melee.contains("<white><head:Alice><red>Alice[2]"));
        assertTrue(melee.contains("<white><head:Bob><red>Bob[5]"));
        assertTrue(melee.contains("was slain by"));

        String bow = DeathMessageFormatter.formatPlayerDeath(
                DamageCause.PROJECTILE, "Alice", 1, "Bob", 4, null, 27);
        assertTrue(bow.contains("was shot by"));
        assertTrue(bow.contains("27m"));

        String knocked = DeathMessageFormatter.formatPlayerDeath(
                DamageCause.FALL, "Alice", 0, "Bob", 1, null, 10);
        assertTrue(knocked.contains("knocked off a cliff"));

        String lava = DeathMessageFormatter.formatPlayerDeath(
                DamageCause.LAVA, "Alice", 0, "Bob", 1, null, 4);
        assertTrue(lava.contains("lava to escape"));

        String explosion = DeathMessageFormatter.formatPlayerDeath(
                DamageCause.ENTITY_EXPLOSION, "Alice", 0, "Bob", 1, null, 4);
        assertTrue(explosion.contains("blown up by"));
    }

    @Test
    void formatsMobKillsByCause() {
        String zombie = DeathMessageFormatter.formatPlayerDeath(
                DamageCause.ENTITY_ATTACK, "Alice", 1, null, 0, "Zombie", 0);
        assertTrue(zombie.contains("Alice"));
        assertTrue(zombie.contains("was slain by Zombie."));

        String skeleton = DeathMessageFormatter.formatPlayerDeath(
                DamageCause.PROJECTILE, "Alice", 1, null, 0, "Skeleton", 0);
        assertTrue(skeleton.contains("Skeleton"));
        assertTrue(skeleton.contains("was shot by"));

        String creeper = DeathMessageFormatter.formatPlayerDeath(
                DamageCause.ENTITY_EXPLOSION, "Alice", 1, null, 0, "Creeper", 0);
        assertTrue(creeper.contains("Creeper"));
        assertTrue(creeper.contains("blown up by"));
    }

    @Test
    void formatsEnvironmentalDeathsAndFallback() {
        assertTrue(DeathMessageFormatter.formatPlayerDeath(DamageCause.FALL, "Alice", 3, null, 0, null, 0)
                .contains("fell from a high place"));
        assertTrue(DeathMessageFormatter.formatPlayerDeath(DamageCause.LAVA, "Alice", 0, null, 0, null, 0)
                .contains("swim in lava"));
        assertTrue(DeathMessageFormatter.formatPlayerDeath(DamageCause.FIRE_TICK, "Alice", 0, null, 0, null, 0)
                .contains("burned to death"));
        assertTrue(DeathMessageFormatter.formatPlayerDeath(DamageCause.DROWNING, "Alice", 0, null, 0, null, 0)
                .contains("drowned"));
        assertTrue(DeathMessageFormatter.formatPlayerDeath(DamageCause.SUFFOCATION, "Alice", 0, null, 0, null, 0)
                .contains("suffocated"));
        assertTrue(DeathMessageFormatter.formatPlayerDeath(DamageCause.VOID, "Alice", 0, null, 0, null, 0)
                .contains("fell out of the world"));
        assertTrue(DeathMessageFormatter.formatPlayerDeath(DamageCause.WORLD_BORDER, "Alice", 0, null, 0, null, 0)
                .contains("world border"));
        assertTrue(DeathMessageFormatter.formatPlayerDeath(null, "Alice", 0, null, 0, null, 0)
                .contains("died"));
    }

    @Test
    void formatsCombatLoggerAndDisqualifyDeaths() {
        String loggerKill = DeathMessageFormatter.formatCombatLoggerKill("Alice", 2, "Bob", 4);
        assertTrue(loggerKill.contains("Combat-Logger"));
        assertTrue(loggerKill.contains("Alice"));
        assertTrue(loggerKill.contains("2"));
        assertTrue(loggerKill.contains("Bob"));
        assertTrue(loggerKill.contains("4"));

        String loggerDeath = DeathMessageFormatter.formatCombatLoggerDeath("Alice", 2);
        assertTrue(loggerDeath.contains("Combat-Logger"));
        assertTrue(loggerDeath.contains("Alice"));
        assertTrue(loggerDeath.contains("2"));
        assertFalse(loggerDeath.contains("<player>"));

        String disqualify = DeathMessageFormatter.formatDisqualify("Alice", 3);
        assertTrue(disqualify.contains("Alice"));
        assertTrue(disqualify.contains("3"));
        assertTrue(disqualify.contains("disqualified"));
    }

    @Test
    void usesCustomizedMessageConfigTemplates() throws Exception {
        MessageConfig config = new MessageConfig();
        Field fallField = MessageConfig.Death.class.getDeclaredField("fall");
        fallField.setAccessible(true);
        fallField.set(config.getDeath(), "<prefix> <player> (<player_kills>) tripped!");

        Message.init(config, (MainConfig) null);

        String formatted = DeathMessageFormatter.formatPlayerDeath(DamageCause.FALL, "Alice", 7, null, 0, null, 0);
        assertEquals(config.getPrefix() + " Alice (7) tripped!", formatted);
    }

    @Test
    void resolvesMobEntitiesAndEscapesCustomNameTags() {
        Player victim = mockEntity(Player.class, UUID.randomUUID(), EntityType.PLAYER, null, null);
        LivingEntity skeleton = mockEntity(LivingEntity.class, UUID.randomUUID(), EntityType.SKELETON, null, null);
        LivingEntity namedZombie = mockEntity(
                LivingEntity.class,
                UUID.randomUUID(),
                EntityType.ZOMBIE,
                Component.text("<click:run_command:/suicide>Boss"),
                null);
        Projectile arrow = mockEntity(Projectile.class, UUID.randomUUID(), EntityType.ARROW, null, skeleton);
        Projectile selfArrow = mockEntity(Projectile.class, UUID.randomUUID(), EntityType.ARROW, null, victim);
        AreaEffectCloud dragonBreath =
                mockEntity(AreaEffectCloud.class, UUID.randomUUID(), EntityType.AREA_EFFECT_CLOUD, null, skeleton);
        AreaEffectCloud sourcelessCloud =
                mockEntity(AreaEffectCloud.class, UUID.randomUUID(), EntityType.AREA_EFFECT_CLOUD, null, null);

        assertSame(skeleton, DeathMessageFormatter.resolveKillerEntity(victim, damageEvent(arrow, victim)));
        assertNull(DeathMessageFormatter.resolveKillerEntity(victim, damageEvent(selfArrow, victim)));
        assertSame(skeleton, DeathMessageFormatter.resolveKillerEntity(victim, damageEvent(dragonBreath, victim)));
        assertNull(DeathMessageFormatter.resolveKillerEntity(victim, damageEvent(sourcelessCloud, victim)));

        assertEquals("Skeleton", DeathMessageFormatter.formatEntityName(skeleton));
        assertEquals("\\<click:run_command:/suicide>Boss", DeathMessageFormatter.formatEntityName(namedZombie));
    }

    @Test
    void treatsHotBlockContactAsFire() {
        assertEquals(DamageCause.FIRE, DeathMessageFormatter.resolveCause(contactEvent(Material.MAGMA_BLOCK)));
        assertEquals(DamageCause.FIRE, DeathMessageFormatter.resolveCause(contactEvent(Material.CAMPFIRE)));
        assertEquals(DamageCause.FIRE, DeathMessageFormatter.resolveCause(contactEvent(Material.SOUL_CAMPFIRE)));
        assertEquals(DamageCause.CONTACT, DeathMessageFormatter.resolveCause(contactEvent(Material.CACTUS)));
        assertNull(DeathMessageFormatter.resolveCause(null));
    }

    @SuppressWarnings({"deprecation", "removal"})
    private static EntityDamageByBlockEvent contactEvent(Material type) {
        Player victim = mockEntity(Player.class, UUID.randomUUID(), EntityType.PLAYER, null, null);
        Block block = (Block) Proxy.newProxyInstance(
                Block.class.getClassLoader(),
                new Class<?>[] {Block.class},
                (p, m, a) -> m.getName().equals("getType") ? type : null);
        DamageSource source = (DamageSource) Proxy.newProxyInstance(
                DamageSource.class.getClassLoader(), new Class<?>[] {DamageSource.class}, (p, m, a) -> null);
        return new EntityDamageByBlockEvent(block, null, victim, DamageCause.CONTACT, source, 1.0);
    }

    @SuppressWarnings({"deprecation", "removal"})
    private static EntityDamageByEntityEvent damageEvent(Entity damager, Entity victim) {
        DamageSource source = (DamageSource) Proxy.newProxyInstance(
                DamageSource.class.getClassLoader(), new Class<?>[] {DamageSource.class}, (p, m, a) -> null);
        return new EntityDamageByEntityEvent(damager, victim, DamageCause.ENTITY_ATTACK, source, 4.0);
    }

    @SuppressWarnings("unchecked")
    private static <T extends Entity> T mockEntity(
            Class<T> iface, UUID id, EntityType type, Component customName, Object source) {
        return (T) Proxy.newProxyInstance(iface.getClassLoader(), new Class<?>[] {iface}, (proxy, method, args) ->
                switch (method.getName()) {
                    case "getUniqueId" -> id;
                    case "getType" -> type;
                    case "customName" -> customName;
                    case "getShooter", "getSource" -> source;
                    case "equals" -> proxy == args[0];
                    case "hashCode" -> System.identityHashCode(proxy);
                    default -> null;
                });
    }
}
