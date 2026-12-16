package org.hanayori.scilla.scenario.impl;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.hanayori.aster.component.Inject;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.aster.schedule.Schedulers;
import org.hanayori.scilla.api.event.ScillaBorderShrunkEvent;
import org.hanayori.scilla.api.event.ScillaPlayerScatterEvent;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.utils.ItemStackUtils;
import org.hanayori.scilla.utils.UHCUtils;

public class SkyHighScenario extends Scenario {

    @Inject
    private GameService gameService;

    private ScheduledTask task;

    @Override
    public String getName() {
        return "Sky High";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.WATER_BUCKET)
                .name("<#74D2ED>" + getName())
                .lore(
                        "<gray>Player start with 2 stack of block, 16 pumpkin, 32 snow block",
                        "<gray>and diamond shovel. When border shrunk to 500x500 player must",
                        "<gray>go above Y:150 or talking 1 damage every 30 seconds.")
                .build();
    }

    @EventHandler(ignoreCancelled = true)
    public void handleBlockBreakEvent(BlockBreakEvent event) {
        Block block = event.getBlock();

        if (block.getType() == Material.SNOW_BLOCK) {
            event.setCancelled(true);
            block.setType(Material.AIR);
            block.getState().update();
            UHCUtils.dropItem(block.getLocation(), new ItemStack(Material.SNOW_BLOCK));
        } else if (block.getType() == Material.SAND) {
            event.setCancelled(true);
            block.setType(Material.AIR);
            block.getState().update();
            UHCUtils.dropItem(block.getLocation(), new ItemStack(Material.GLASS));
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void handlePlayerScatter(ScillaPlayerScatterEvent event) {
        Player player = event.getPlayer();
        PlayerInventory inventory = player.getInventory();

        inventory.addItem(ItemStackUtils.of(Material.BRICK, 64));
        inventory.addItem(ItemStackUtils.of(Material.BRICK, 64));
        inventory.addItem(ItemStackUtils.of(Material.SNOW_BLOCK, 32));
        inventory.addItem(ItemStackUtils.of(Material.PUMPKIN, 16));
        inventory.addItem(ItemStackUtils.of(Material.DIAMOND_SHOVEL));
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void handleBorderShrunk(ScillaBorderShrunkEvent event) {
        if (event.getSize() == 500) {
            if (task != null) {
                task.cancel();
            }
            task = Schedulers.getGlobalScheduler()
                    .runTimer(
                            () -> gameService
                                    .getRegistry()
                                    .getAlivePlayers()
                                    .forEach(uuid -> {
                                        Player player = Bukkit.getPlayer(uuid);
                                        if (player != null && player.getLocation().getY() <= 150) {
                                            player.sendRichMessage(
                                                    "<red><bold>Please go above Y:150 to prevent this damage.");
                                            player.damage(1);
                                        }
                                    }),
                            1L,
                            600L);
        }
    }

    @Override
    public void onDisable() {
        if (task != null) {
            task.cancel();
            task = null;
        }
    }
}
