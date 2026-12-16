package org.hanayori.scilla.scenario.impl;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.utils.Message;

public class LightOutScenario extends Scenario {

    @Override
    public String getName() {
        return "Light Out";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.TORCH)
                .name("<#74D2ED>" + getName())
                .lore("<gray>Torch cannot be placed.")
                .build();
    }

    @EventHandler
    public void handlePlayerBlockPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        Material type = event.getBlock().getType();

        if (type == Material.TORCH || type == Material.WALL_TORCH) {
            event.setCancelled(true);
            player.sendRichMessage(Message.SCENARIO_BLOCK_ACTION.replace("<scenario>", this.getName()));
        }
    }
}
