package org.hanayori.scilla.scenario.impl;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.metadata.MetaKey;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.utils.Metadata;
import org.hanayori.scilla.utils.scenario.Coffin;

import java.util.Arrays;
import java.util.Objects;

public class TimebombScenario extends Scenario {

    public static MetaKey<Location> CHEST_KEY = MetaKey.create("scilla:timebomb-chest-key", Location.class);

    @Override
    public String getName() {
        return "Timebomb";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.TNT)
                .name("<#74D2ED>" + getName())
                .lore("<gray>When player died their stuff will be in the chest", "<gray>that have 30 seconds to loot it.")
                .build();
    }

    @EventHandler
    public void handlePlayerDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        Player killer = victim.getKiller();

        ItemStack[] contents = Arrays.stream(victim.getInventory().getContents())
                .filter(Objects::nonNull)
                .toArray(ItemStack[]::new);

        ItemStack[] armor = Arrays.stream(victim.getInventory().getArmorContents())
                .filter(Objects::nonNull)
                .toArray(ItemStack[]::new);

        Coffin coffin = new Coffin(victim, killer, contents, armor);
        coffin.spawn(victim.getLocation());

        event.getDrops().clear();
    }

    @EventHandler
    public void handleBlockBreak(BlockBreakEvent event) {
        Block block = event.getBlock();
        if (block.getType() == Material.CHEST) {
            Metadata.provideForBlock(block).get(CHEST_KEY).ifPresent(location -> event.setCancelled(true));
        }
    }
}
