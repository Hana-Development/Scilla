package org.hanayori.scilla.scenario.impl;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.aster.schedule.Schedulers;
import org.hanayori.scilla.scenario.Scenario;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Predicate;

public class TimberScenario extends Scenario {

    @Override
    public String getName() {
        return "Timber";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.WOODEN_AXE)
                .name("<#74D2ED>" + getName())
                .lore("<gray>When you break a tree, the entire logs of that tree will come off.")
                .build();
    }

    @EventHandler
    public void handleBlockBreakEvent(BlockBreakEvent event) {
        Player player = event.getPlayer();

        if (event.isCancelled() || player.getGameMode() == GameMode.CREATIVE) return;

        Block block = event.getBlock();
        if (Tag.LOGS.isTagged(block.getType())) {
            List<Vector> treeLogs = new ArrayList<>(floodFind(block, b -> Tag.LOGS.isTagged(b.getType())));

            World world = block.getWorld();
            treeLogs.sort(Comparator.comparingDouble(
                    v -> v.distance(block.getLocation().toVector())));

            final int[] index = {0};
            final AtomicReference<ScheduledTask> taskHolder = new AtomicReference<>();
            ScheduledTask task = Schedulers.getLocationScheduler(block.getLocation())
                    .runTimer(
                            () -> {
                                if (index[0] >= treeLogs.size()) {
                                    ScheduledTask current = taskHolder.get();
                                    if (current != null) {
                                        current.cancel();
                                    }
                                    return;
                                }

                                Vector v = treeLogs.get(index[0]);
                                Block wood = world.getBlockAt(v.getBlockX(), v.getBlockY(), v.getBlockZ());

                                if (Tag.LOGS.isTagged(wood.getType())) {
                                    wood.breakNaturally(true);
                                }

                                index[0]++;
                            },
                            1L,
                            4L);
            taskHolder.set(task);
        }
    }

    private Set<Vector> floodFind(Block origin, Predicate<Block> isInside) {
        Set<Vector> found = new HashSet<>();
        Queue<Block> queue = new ArrayDeque<>();
        queue.add(origin);
        found.add(new Vector(origin.getX(), origin.getY(), origin.getZ()));

        while (!queue.isEmpty() && found.size() < 48) {
            final Block current = queue.remove();

            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        if (dx == 0 && dy == 0 && dz == 0) continue;
                        final Block neighbor = current.getRelative(dx, dy, dz);
                        final Vector neighborPos = new Vector(neighbor.getX(), neighbor.getY(), neighbor.getZ());
                        if (isInside.test(neighbor) && found.add(neighborPos)) {
                            queue.add(neighbor);
                        }
                    }
                }
            }
        }
        return found;
    }
}
