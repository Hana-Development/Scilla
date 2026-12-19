package org.hanayori.scilla.scenario.impl;

import org.bukkit.Material;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.utils.Message;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

public class WebLimitScenario extends Scenario {

    @Override
    public String getName() {
        return "Web Limit";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.COBWEB)
                .name("<#74D2ED>" + getName())
                .lore("<gray>Players will be limited to having", "<gray>8 cobwebs in their inventory at one time.")
                .build();
    }

    @EventHandler
    public void handlePlayerHeldItem(PlayerItemHeldEvent event) {
        Player player = event.getPlayer();
        PlayerInventory inventory = player.getInventory();

        ItemStack newItem = inventory.getItem(event.getNewSlot());
        ItemStack prevItem = inventory.getItem(event.getPreviousSlot());

        boolean newIsWeb = isWeb(newItem);
        boolean prevIsWeb = isWeb(prevItem);

        if (!newIsWeb && !prevIsWeb) return;

        int totalWebs = 0;
        ItemStack[] contents = inventory.getContents();
        for (ItemStack item : contents) {
            if (isWeb(item)) {
                totalWebs += item.getAmount();
            }
        }

        int limit = 8;
        if (totalWebs > limit) {
            int keepSlot = newIsWeb ? event.getNewSlot() : event.getPreviousSlot();
            int excess = totalWebs - limit;

            ItemStack keepItem = inventory.getItem(keepSlot);
            if (isWeb(keepItem)) {
                if (keepItem.getAmount() > limit) {
                    excess += (keepItem.getAmount() - limit);
                    keepItem.setAmount(limit);
                }
            }

            for (int i = contents.length - 1; i >= 0 && excess > 0; i--) {
                if (i == keepSlot) continue;

                ItemStack item = contents[i];
                if (isWeb(item)) {
                    int amount = item.getAmount();

                    if (amount <= excess) {
                        inventory.clear(i);
                        excess -= amount;
                    } else {
                        item.setAmount(amount - excess);
                        excess = 0;
                    }
                }
            }

            player.sendRichMessage(Message.WEB_LIMIT_REACHED);
        }
    }

    private boolean isWeb(ItemStack item) {
        return item != null && item.getType() == Material.COBWEB;
    }
}
