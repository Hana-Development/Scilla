package org.hanayori.scilla.scenario.impl;

import io.papermc.paper.event.player.PlayerInventorySlotChangeEvent;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.ItemStack;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.aster.schedule.Schedulers;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.utils.PlayerUtils;

public class OneHandedScenario extends Scenario {

    @Override
    public String getName() {
        return "One Handed";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.TOTEM_OF_UNDYING)
                .name("<#74D2ED>" + getName())
                .lore("<gray>Off-hand cannot be used.")
                .build();
    }

    @Override
    public void onEnable() {
        Bukkit.getOnlinePlayers()
                .forEach(player -> Schedulers.getEntityScheduler(player).execute(() -> emptyOffHand(player)));
    }

    @EventHandler
    public void handleSwapHand(PlayerSwapHandItemsEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public void handleInventoryClick(InventoryClickEvent event) {
        if (event.getClick() == ClickType.SWAP_OFFHAND) {
            event.setCancelled(true);
        }
    }

    /** Catches every other way into the off-hand: clicks, drags, shift-clicks, dispensers, kits and restored inventories. */
    @EventHandler
    public void handleSlotChange(PlayerInventorySlotChangeEvent event) {
        emptyOffHand(event.getPlayer());
    }

    private void emptyOffHand(Player player) {
        ItemStack item = PlayerUtils.getItemInOffHand(player);
        if (item.isEmpty()) {
            return;
        }

        // Copy first: the returned stack may be a live view of the slot being cleared.
        ItemStack moved = item.clone();
        PlayerUtils.setItemInOffHand(player, null);
        player.give(moved);
    }
}
