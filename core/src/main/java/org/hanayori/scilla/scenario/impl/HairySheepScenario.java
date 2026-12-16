package org.hanayori.scilla.scenario.impl;

import org.bukkit.Material;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.utils.UHCUtils;
import org.bukkit.entity.Sheep;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerShearEntityEvent;
import org.bukkit.inventory.ItemStack;

public class HairySheepScenario extends Scenario {

    @Override
    public String getName() {
        return "Hairy Sheep";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.STRING)
                .name("<#74D2ED>" + getName())
                .lore("<gray>Sheep will always drop string when sheared", "<gray>or died if they didn't sheared.")
                .build();
    }

    @EventHandler
    public void handleSheepDeath(EntityDeathEvent event) {
        if (event.getEntity() instanceof Sheep sheep) {
            if (!sheep.isSheared()) {
                UHCUtils.dropItem(sheep.getLocation(), new ItemStack(Material.STRING));
            }
        }
    }

    @EventHandler
    public void handleSheepShear(PlayerShearEntityEvent event) {
        if (event.getEntity() instanceof Sheep sheep) {
            UHCUtils.dropItem(sheep.getLocation(), new ItemStack(Material.STRING));
        }
    }
}
