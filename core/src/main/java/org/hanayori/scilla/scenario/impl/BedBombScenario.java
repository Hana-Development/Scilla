package org.hanayori.scilla.scenario.impl;

import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.hanayori.aster.component.Inject;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.scenario.Scenario;

public class BedBombScenario extends Scenario {

    @Inject
    private GameService gameService;

    @Override
    public String getName() {
        return "Bed Bomb";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.RED_BED)
                .name("<#74D2ED>" + getName())
                .lore("<gray>Bed will be explode in any world!")
                .build();
    }

    @EventHandler
    public void handleBedInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        Block block = event.getClickedBlock();
        if (block == null) return;

        World world = block.getWorld();
        if (!world.getName().equals(gameService.getRegistry().getUhcWorld())) return;

        if (Tag.BEDS.isTagged(block.getType())) {
            event.setCancelled(true);
            block.getWorld().createExplosion(block.getLocation(), 4.0f);
        }
    }
}
