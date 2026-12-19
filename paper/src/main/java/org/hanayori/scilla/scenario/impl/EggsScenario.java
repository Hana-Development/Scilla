package org.hanayori.scilla.scenario.impl;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Chicken;
import org.bukkit.entity.Egg;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.inventory.ItemStack;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.scenario.Scenario;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class EggsScenario extends Scenario {

    private static final List<EntityType> SPAWNABLE_TYPES = buildSpawnableTypes();

    private static List<EntityType> buildSpawnableTypes() {
        List<EntityType> types = new ArrayList<>();
        for (EntityType type : EntityType.values()) {
            if (type.isAlive() && type.isSpawnable() && type != EntityType.VILLAGER) {
                types.add(type);
            }
        }
        return List.copyOf(types);
    }

    @Override
    public String getName() {
        return "Eggs";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.EGG)
                .name("<#74D2ED>" + getName())
                .lore(
                        "<gray>When you throw an egg any mob/animal in the",
                        "<gray>game can come out of the egg. Chicken have",
                        "<gray>30% chance to drop an egg.")
                .build();
    }

    @EventHandler
    public void handleEggHit(ProjectileHitEvent event) {
        Projectile proj = event.getEntity();

        if (!(proj instanceof Egg)) return;

        EntityType type = SPAWNABLE_TYPES.get(ThreadLocalRandom.current().nextInt(SPAWNABLE_TYPES.size()));

        Location loc = proj.getLocation();
        World world = proj.getWorld();

        world.spawnEntity(loc, type);
    }

    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        Entity entity = event.getEntity();

        if (!(entity instanceof Chicken)) return;

        double chance = 0.3;
        if (ThreadLocalRandom.current().nextDouble() > chance) return;

        event.getDrops().add(new ItemStack(Material.EGG));
    }
}
