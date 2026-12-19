package org.hanayori.scilla.scenario.impl;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.aster.schedule.Schedulers;
import org.hanayori.scilla.scenario.Scenario;

import java.util.ArrayList;
import java.util.List;

public class WebcageScenario extends Scenario {

    @Override
    public String getName() {
        return "Webcage";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.COBWEB)
                .name("<#74D2ED>" + getName())
                .lore("<gray>Whenever a player dies, a sphere of cobwebs", "<gray>will spawn on where the player has died.")
                .build();
    }

    @EventHandler
    public void handlePlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        Location center = player.getLocation();

        Schedulers.getAsyncScheduler().run(() -> {
            List<Location> sphereLocations = getSphere(center);

            Schedulers.getLocationScheduler(center).run(() -> {
                for (Location loc : sphereLocations) {
                    if (loc.getBlock().getType() == Material.AIR) {
                        loc.getBlock().setType(Material.COBWEB);
                    }
                }
            });
        });
    }

    private List<Location> getSphere(Location centerBlock) {
        int radius = 5;
        List<Location> circleBlocks = new ArrayList<>(radius * radius * 4);

        int bx = centerBlock.getBlockX();
        int by = centerBlock.getBlockY();
        int bz = centerBlock.getBlockZ();

        for (int x = bx - radius; x <= bx + radius; x++) {
            int dx = bx - x;
            int dx2 = dx * dx;

            for (int z = bz - radius; z <= bz + radius; z++) {
                int dz = bz - z;
                int dz2 = dz * dz;
                int xzDistance = dx2 + dz2;

                int radiusSquared = radius * radius;
                if (xzDistance <= radiusSquared) {
                    for (int y = by - radius; y <= by + radius; y++) {
                        int dy = by - y;
                        int distance = xzDistance + (dy * dy);

                        int innerRadiusSquared = (radius - 1) * (radius - 1);
                        if (distance <= radiusSquared && distance >= innerRadiusSquared) {
                            circleBlocks.add(new Location(centerBlock.getWorld(), x, y, z));
                        }
                    }
                }
            }
        }

        return circleBlocks;
    }
}
