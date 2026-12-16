package org.hanayori.scilla.scenario.impl;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Creeper;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.scenario.Scenario;

public class VengefulSpiritScenario extends Scenario {

    @Override
    public String getName() {
        return "Vengeful Spirit";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.SKELETON_SKULL)
                .name("<#74D2ED>" + getName())
                .lore("<gray>When a player dies, a Charged Creeper spawns", "<gray>directly on their corpse.")
                .build();
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        Player killer = victim.getKiller();

        if (killer == null) return;

        Location location = victim.getLocation().clone();
        World world = location.getWorld();
        if (world != null) {
            world.spawn(location, Creeper.class, creeper -> creeper.setPowered(true));
        }
    }
}
