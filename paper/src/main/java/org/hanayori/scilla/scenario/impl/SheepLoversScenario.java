package org.hanayori.scilla.scenario.impl;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.entity.Sheep;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.utils.PlayerUtils;
import org.hanayori.scilla.utils.UHCUtils;

import java.util.concurrent.ThreadLocalRandom;

public class SheepLoversScenario extends Scenario {

    @Override
    public String getName() {
        return "Sheep Lovers";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.SHEARS)
                .name("<#74D2ED>" + getName())
                .lore("<gray>Shearing sheep have 5% chance to drop gold ingot.")
                .build();
    }

    @EventHandler
    public void handleSheepShear(PlayerInteractAtEntityEvent event) {
        Player player = event.getPlayer();

        if (event.getRightClicked() instanceof Sheep sheep
                && PlayerUtils.getItemInHand(player).getType() == Material.SHEARS
                && !sheep.isSheared()) {
            if (ThreadLocalRandom.current().nextInt(100) < 5) {
                UHCUtils.dropItem(sheep.getLocation(), new ItemStack(Material.GOLD_INGOT));
            }
        }
    }
}
