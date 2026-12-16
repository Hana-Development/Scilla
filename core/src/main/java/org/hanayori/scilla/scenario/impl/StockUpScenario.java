package org.hanayori.scilla.scenario.impl;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.Scilla;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.utils.PlayerUtils;

import java.util.UUID;

public class StockUpScenario extends Scenario {

    @Override
    public String getName() {
        return "Stock Up";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.GOLDEN_PICKAXE)
                .name("<#74D2ED>" + getName())
                .lore("<gray>When player died other alive players will", "<gray>receive 1 full heart.")
                .build();
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();

        for (UUID uuid : Scilla.getService(GameService.class).getRegistry().getAlivePlayers()) {
            Player online = Bukkit.getPlayer(uuid);
            if (online != null && online != player) {
                PlayerUtils.setMaxHealth(online, PlayerUtils.getMaxHealth(online) + 2);
            }
        }
    }
}
