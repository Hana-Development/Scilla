package org.hanayori.scilla.scenario.impl;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.hanayori.aster.component.Inject;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.aster.schedule.Schedulers;
import org.hanayori.scilla.api.event.ScillaPlayerScatterEvent;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.utils.ItemStackUtils;

public class PearlGiverScenario extends Scenario {

    @Inject
    private GameService gameService;

    @Override
    public String getName() {
        return "Pearl Giver";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.ENDER_PEARL)
                .name("<#74D2ED>" + getName())
                .lore(
                        "<gray>Player start with 3 ender pearl and when someone died",
                        "<gray>all alive players will receive 1 ender pearl.")
                .build();
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void handlePlayerScatter(ScillaPlayerScatterEvent event) {
        Player player = event.getPlayer();

        player.give(ItemStackUtils.of(Material.ENDER_PEARL, 3));
    }

    @EventHandler
    public void handlePlayerDeath(PlayerDeathEvent event) {
        gameService.getRegistry().getAlivePlayers().forEach(uuid -> {
            Player player = Bukkit.getPlayer(uuid);
            if (player != null) {
                Schedulers.getEntityScheduler(player)
                        .execute(() -> player.give(ItemStackUtils.of(Material.ENDER_PEARL)));
            }
        });
    }
}
