package org.hanayori.scilla.scenario.impl;

import org.bukkit.Material;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.api.event.ScillaPlayerScatterEvent;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.utils.ItemStackUtils;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

public class PuppyPowerScenario extends Scenario {

    @Override
    public String getName() {
        return "Puppy Power";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.BONE)
                .name("<#74D2ED>" + getName())
                .lore("<gray>Player start with 64 rotten flesh, 64 bone and", "<gray>64 wolf spawn egg.")
                .build();
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void handlePlayerScatter(ScillaPlayerScatterEvent event) {
        Player player = event.getPlayer();
        PlayerInventory inventory = player.getInventory();

        inventory.addItem(ItemStackUtils.of(Material.ROTTEN_FLESH, 64));
        inventory.addItem(ItemStackUtils.of(Material.BONE, 64));
        inventory.addItem(ItemStackUtils.of(Material.WOLF_SPAWN_EGG, 64));
    }
}
