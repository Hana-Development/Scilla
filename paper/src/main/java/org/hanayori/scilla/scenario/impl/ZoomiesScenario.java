package org.hanayori.scilla.scenario.impl;

import org.bukkit.Material;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.scenario.Scenario;
import org.bukkit.entity.Monster;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class ZoomiesScenario extends Scenario {

    private static final PotionEffect SPEED_EFFECT =
            new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 2, true, true);

    @Override
    public String getName() {
        return "Zoomies";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.ZOMBIE_HEAD)
                .name("<#74D2ED>" + getName())
                .lore("<gray>All mobs will spawn with Speed III effect.")
                .build();
    }

    @EventHandler(ignoreCancelled = true)
    public void handleMobSpawn(CreatureSpawnEvent event) {
        if (event.getEntity() instanceof Monster monster) {
            monster.addPotionEffect(SPEED_EFFECT);
        }
    }
}
