package org.hanayori.scilla.scenario.impl;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.aster.schedule.Schedulers;
import org.hanayori.scilla.Scilla;
import org.hanayori.scilla.api.event.ScillaGracePeriodEndEvent;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.team.Team;
import org.hanayori.scilla.utils.ItemStackUtils;
import org.hanayori.scilla.utils.PlayerUtils;
import org.hanayori.aster.util.text.TextUtil;
import org.hanayori.scilla.utils.UHCUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class TrackerScenario extends Scenario {

    private ScheduledTask task;

    @Override
    public String getName() {
        return "Tracker";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.COMPASS)
                .name("<#74D2ED>" + getName())
                .lore(
                        "<gray>When PVP Enabled all players will receive a Tracker Compass",
                        "<gray>that track closest player location.")
                .build();
    }

    @EventHandler
    public void handlePvpEnabled(ScillaGracePeriodEndEvent event) {
        GameService gameService = Scilla.getService(GameService.class);
        List<UUID> uuids = gameService.getRegistry().getAlivePlayers();
        uuids.forEach(uuid -> {
            Player player = Bukkit.getPlayer(uuid);
            if (player != null) {
                player.getInventory().addItem(ItemStackUtils.of(Material.COMPASS));
            }
        });

        if (task != null) {
            task.cancel();
        }
        task = Schedulers.getGlobalScheduler()
                .runTimer(
                        () -> {
                            List<UUID> aliveUuids = gameService.getRegistry().getAlivePlayers();
                            if (aliveUuids.isEmpty()) {
                                return;
                            }

                            List<Player> alivePlayers = new ArrayList<>(aliveUuids.size());
                            for (UUID uuid : aliveUuids) {
                                Player online = Bukkit.getPlayer(uuid);
                                if (online != null) {
                                    alivePlayers.add(online);
                                }
                            }

                            for (Player player : alivePlayers) {
                                ItemStack item = PlayerUtils.getItemInHand(player);
                                if (item.getType() != Material.COMPASS) {
                                    continue;
                                }

                                Location location = player.getLocation();
                                World world = location.getWorld();
                                if (world == null) {
                                    continue;
                                }

                                Team playerTeam = UHCUtils.getTeam(player);
                                Player closest = null;
                                double closestDistSq = 1000.0 * 1000.0;

                                for (Player candidate : alivePlayers) {
                                    if (candidate == player) {
                                        continue;
                                    }
                                    if (playerTeam != null && playerTeam.isSame(UHCUtils.getTeam(candidate))) {
                                        continue;
                                    }
                                    Location candidateLoc = candidate.getLocation();
                                    if (candidateLoc.getWorld() != world) {
                                        continue;
                                    }
                                    double distSq = location.distanceSquared(candidateLoc);
                                    if (distSq < closestDistSq) {
                                        closestDistSq = distSq;
                                        closest = candidate;
                                    }
                                }

                                if (closest == null) {
                                    changeItemName(item, "<red>Failed to find nearest player.");
                                } else {
                                    changeItemName(
                                            item,
                                            "<aqua>" + closest.getName() + "<gray>: <white>"
                                                    + Math.round(Math.sqrt(closestDistSq)) + " Block(s)");
                                    player.setCompassTarget(closest.getLocation());
                                }
                            }
                        },
                        20L,
                        20L);
    }

    @Override
    public void onDisable() {
        if (task != null) {
            task.cancel();
        }
    }

    private void changeItemName(ItemStack stack, String name) {
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            meta.displayName(TextUtil.colorize(name));
            stack.setItemMeta(meta);
        }
    }
}
