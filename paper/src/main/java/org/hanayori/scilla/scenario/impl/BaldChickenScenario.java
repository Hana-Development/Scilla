package org.hanayori.scilla.scenario.impl;

import org.bukkit.Material;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.utils.ItemStackUtils;
import org.bukkit.entity.Skeleton;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;

public class BaldChickenScenario extends Scenario {

    @Override
    public String getName() {
        return "Bald Chicken";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.CHICKEN)
                .name("<#74D2ED>" + getName())
                .lore(
                        "<gray>Chickens do not drop feathers, instead skeletons",
                        "<gray>will always drop 3 arrows upon their death.")
                .build();
    }

    @EventHandler
    public void handleEntityDeath(EntityDeathEvent event) {
        if (event.getEntity() instanceof Skeleton) {
            event.getDrops().removeIf(item -> item != null && item.getType() == Material.ARROW);
            event.getDrops().add(ItemStackUtils.of(Material.ARROW, 3));
        }
    }
}
