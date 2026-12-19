package org.hanayori.scilla.scenario.util;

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
import org.hanayori.aster.component.Inject;
import org.hanayori.aster.hologram.Hologram;
import org.hanayori.aster.schedule.Schedulers;
import org.hanayori.scilla.scenario.ScenarioService;
import org.hanayori.scilla.team.Team;
import org.hanayori.scilla.utils.GoldenHead;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.PlayerUtils;
import org.hanayori.scilla.utils.UHCUtils;
import org.hanayori.scilla.utils.Utilities;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;

@RequiredArgsConstructor
public class Coffin {

    private static final Map<Location, Coffin> CHESTS = new ConcurrentHashMap<>();

    @Inject
    private ScenarioService scenarioService;

    private final Player victim;
    private final Player killer;

    private final ItemStack[] items;
    private final ItemStack[] armors;

    private int time = 30;
    private Team lockedTeam;

    public static boolean isCoffin(Block block) {
        return CHESTS.containsKey(block.getLocation());
    }

    public static Team getLockedTeam(Block block) {
        Coffin coffin = CHESTS.get(block.getLocation());
        return coffin == null ? null : coffin.lockedTeam;
    }

    public void spawn(Location location) {
        Block chest = location.getBlock();
        chest.setType(Material.CHEST);
        chest.getRelative(BlockFace.UP).setType(Material.AIR);
        if (scenarioService.isEnabled("Safeloot") && killer != null) {
            this.lockedTeam = UHCUtils.getTeam(killer);
        }
        CHESTS.put(chest.getLocation(), this);

        Block anotherChest;
        int totalSlot = armors.length + items.length + scenarioService.getDroppedItems().size() + 1;
        if (totalSlot > 27) {
            anotherChest = chest.getRelative(BlockFace.EAST);
            anotherChest.setType(Material.CHEST);
            anotherChest.getRelative(BlockFace.UP).setType(Material.AIR);
            new DoubleChestConnector(chest, anotherChest).connect();

            CHESTS.put(anotherChest.getLocation(), this);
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
        ScheduledTask task = Schedulers.getLocationScheduler(chest.getLocation()).runTimer(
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

        CHESTS.remove(block.getLocation());
        block.setType(Material.AIR);
    }
}
