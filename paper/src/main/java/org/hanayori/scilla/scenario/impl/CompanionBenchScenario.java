package org.hanayori.scilla.scenario.impl;

import org.hanayori.scilla.utils.Message;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.ItemSpawnEvent;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.api.event.ScillaPlayerScatterEvent;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.utils.ItemStackUtils;
import org.hanayori.scilla.utils.PlayerUtils;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class CompanionBenchScenario extends Scenario {

    private final Map<UUID, String> workBenchLocation = new ConcurrentHashMap<>();

    @Override
    public String getName() {
        return "Companion Bench";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.CRAFTING_TABLE)
                .name("<#74D2ED>" + getName())
                .lore(
                        "<gray>You will get a Crafting Table at the game start",
                        "<gray>you cannot craft another crafting table or use",
                        "<gray>other crafting table.")
                .build();
    }

    @EventHandler
    public void handleCraftItem(PrepareItemCraftEvent event) {
        ItemStack item = event.getInventory().getResult();
        if (item == null || item.getType() != Material.CRAFTING_TABLE) return;

        event.getInventory().setResult(new ItemStack(Material.OAK_LOG));
    }

    @EventHandler(ignoreCancelled = true)
    public void handlePlayerPlaceBlock(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        Block block = event.getBlock();

        if (block.getType() != Material.CRAFTING_TABLE) return;

        this.workBenchLocation.put(player.getUniqueId(), block.getLocation().toString());
    }

    @EventHandler(ignoreCancelled = true)
    public void handlePlayerPickup(EntityPickupItemEvent event) {
        if (!(event.getEntity() instanceof Player)) return;

        ItemStack item = event.getItem().getItemStack();

        if (item.getType() != Material.CRAFTING_TABLE) return;

        event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void handlePlayerBreakBlock(BlockBreakEvent event) {
        Player player = event.getPlayer();
        Block block = event.getBlock();
        PlayerInventory inventory = player.getInventory();

        if (block.getType() != Material.CRAFTING_TABLE) return;

        String ownedLocation = this.workBenchLocation.get(player.getUniqueId());
        if (ownedLocation == null) {
            event.setCancelled(true);
            return;
        }

        if (!ownedLocation.equals(block.getLocation().toString())) {
            event.setCancelled(true);
            player.sendRichMessage(Message.COMPANION_BENCH_BREAK_OTHER);
            return;
        }

        if (inventory.firstEmpty() == -1) {
            event.setCancelled(true);
            player.sendRichMessage(Message.COMPANION_BENCH_INVENTORY_FULL);
            return;
        }

        event.setCancelled(true);
        this.workBenchLocation.remove(player.getUniqueId());
        block.setType(Material.AIR);
        inventory.addItem(ItemStackUtils.of(Material.CRAFTING_TABLE));
        PlayerUtils.playSound(player, Sound.ENTITY_EXPERIENCE_ORB_PICKUP);
    }

    @EventHandler(ignoreCancelled = true)
    public void handlePlayerDropItem(PlayerDropItemEvent event) {
        Player player = event.getPlayer();

        if (event.getItemDrop().getItemStack().getType() != Material.CRAFTING_TABLE) return;

        event.setCancelled(true);
        player.sendRichMessage(Message.COMPANION_BENCH_DROP);
    }

    @EventHandler(ignoreCancelled = true)
    public void handlePlayerInteract(PlayerInteractEvent event) {
        if (event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            Player player = event.getPlayer();
            Block block = event.getClickedBlock();
            if (block == null) return;

            if (block.getType() == Material.CRAFTING_TABLE) {
                String ownedLocation = this.workBenchLocation.get(player.getUniqueId());
                if (ownedLocation == null
                        || !ownedLocation.equals(block.getLocation().toString())) {
                    event.setCancelled(true);
                    player.sendRichMessage(Message.COMPANION_BENCH_USE_OTHER);
                }
            }
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void handleItemSpawn(ItemSpawnEvent event) {
        Item item = event.getEntity();
        if (item.getItemStack().getType() == Material.CRAFTING_TABLE) {
            item.remove();
        }
    }

    @EventHandler
    public void handlePlayerQuit(PlayerQuitEvent event) {
        this.workBenchLocation.remove(event.getPlayer().getUniqueId());
    }

    @Override
    public void onDisable() {
        this.workBenchLocation.clear();
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void handlePlayerScatter(ScillaPlayerScatterEvent event) {
        Player player = event.getPlayer();

        player.give(ItemStackUtils.of(Material.CRAFTING_TABLE));
    }
}
