package org.hanayori.scilla.scenario.impl;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.inventory.ItemStack;
import org.hanayori.aster.component.Inject;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.api.event.ScillaGameStartEvent;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.game.GameState;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.utils.Utilities;

public class PermanightScenario extends Scenario {

    @Inject
    private GameService gameService;

    @Override
    public String getName() {
        return "Permanight";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.COAL_BLOCK)
                .name("<#74D2ED>" + getName())
                .lore("<gray>No day time!")
                .build();
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void handleStart(ScillaGameStartEvent event) {
        setNightTime();
    }

    @Override
    public void onEnable() {
        if (gameService.getRegistry().getState() == GameState.INGAME) {
            setNightTime();
        }
    }

    private void setNightTime() {
        World world = Bukkit.getWorld(gameService.getRegistry().getUhcWorld());
        if (world != null) {
            world.setTime(16000);
            Utilities.setGameRule(world, "advance_time", false);
        }
    }
}
