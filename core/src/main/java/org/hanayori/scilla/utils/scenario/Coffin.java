package org.hanayori.scilla.utils.scenario;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import lombok.RequiredArgsConstructor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Chest;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.hanayori.aster.hologram.Hologram;
import org.hanayori.aster.schedule.Schedulers;
import org.hanayori.scilla.Scilla;
import org.hanayori.scilla.scenario.ScenarioService;
import org.hanayori.scilla.scenario.impl.SafelootScenario;
import org.hanayori.scilla.scenario.impl.TimebombScenario;
import org.hanayori.scilla.utils.GoldenHead;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.Metadata;
import org.hanayori.scilla.utils.PlayerUtils;
import org.hanayori.scilla.utils.UHCUtils;
import org.hanayori.scilla.utils.Utilities;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

@RequiredArgsConstructor
public class Coffin {

    private final Player victim;
    private final Player killer;

    private final ItemStack[] items;
    private final ItemStack[] armors;

    private int time = 30;

    public void spawn(Location location) {
        ScenarioService scenarioService = Scilla.getService(ScenarioService.class);
        Block chest = location.getBlock();
        chest.setType(Material.CHEST);
        chest.getRelative(BlockFace.UP).setType(Material.AIR);
        Metadata.provideForBlock(chest).put(TimebombScenario.CHEST_KEY, chest.getLocation());
        if (scenarioService.isEnabled("Safeloot") && killer != null) {
            Metadata.provideForBlock(chest).put(SafelootScenario.CHEST_KEY, UHCUtils.getTeam(killer));
        }

        Block anotherChest;
        int totalSlot = armors.length + items.length + scenarioService.getDroppedItems().size() + 1;
        if (totalSlot > 27) {
            anotherChest = chest.getRelative(BlockFace.EAST);
            anotherChest.setType(Material.CHEST);
            anotherChest.getRelative(BlockFace.UP).setType(Material.AIR);
            new DoubleChestConnector(chest, anotherChest).connect();

            Metadata.provideForBlock(anotherChest).put(TimebombScenario.CHEST_KEY, anotherChest.getLocation());
            if (scenarioService.isEnabled("Safeloot") && killer != null) {
                Metadata.provideForBlock(anotherChest).put(SafelootScenario.CHEST_KEY, UHCUtils.getTeam(killer));
            }
        } else {
            anotherChest = null;
        }

        Chest chestState = (Chest) chest.getState();
        for (ItemStack item : armors) {
            if (item != null && item.getType() != Material.AIR) {
                chestState.getInventory().addItem(item);
            }
        }

        for (ItemStack item : items) {
            if (item != null && item.getType() != Material.AIR) {
                chestState.getInventory().addItem(item);
            }
        }

        for (ItemStack item : scenarioService.getDroppedItems()) {
            if (item != null && item.getType() != Material.AIR) {
                chestState.getInventory().addItem(item);
            }
        }

        chestState.getInventory().addItem(GoldenHead.getItem());

        Location hologramLocation = chest.getLocation().clone().add(anotherChest == null ? 0.5 : 1, 1, 0.5);
        hologramLocation.setYaw(-180);
        hologramLocation.setPitch(0);

        Hologram hologram = Hologram.text(hologramLocation, "<green>30...").spawn();

        AtomicReference<ScheduledTask> taskRef = new AtomicReference<>();
        ScheduledTask task = Schedulers.getGlobalScheduler().runTimer(
                () -> {
                    --time;

                    if (time <= 0) {
                        ScheduledTask current = taskRef.get();
                        if (current != null) {
                            current.cancel();
                        }
                        delete(chest);
                        if (anotherChest != null) {
                            delete(anotherChest);
                        }

                        hologram.remove();
                        PlayerUtils.playSound(chest.getLocation(), Sound.ENTITY_GENERIC_EXPLODE);
                        Utilities.broadcast(Message.TIMEBOMB_EXPLODE.replace("<player>", victim.getName()));
                        return;
                    }

                    String colorTag;
                    if (time <= 5) {
                        PlayerUtils.playSound(hologramLocation, Sound.BLOCK_WOODEN_PRESSURE_PLATE_CLICK_ON);
                        colorTag = "<dark_red>";
                    } else if (time <= 10) {
                        colorTag = "<red>";
                    } else if (time <= 15) {
                        colorTag = "<gold>";
                    } else if (time <= 20) {
                        colorTag = "<yellow>";
                    } else {
                        colorTag = "<green>";
                    }

                    hologram.setLines(List.of(colorTag + time + "..."));
                    hologram.update();
                },
                20L,
                20L);
        taskRef.set(task);
    }

    private void delete(Block block) {
        if (block.getState() instanceof Chest blockState) {
            blockState.getInventory().clear();
        }

        Metadata.provideForBlock(block).clear();
        block.setType(Material.AIR);
    }
}
