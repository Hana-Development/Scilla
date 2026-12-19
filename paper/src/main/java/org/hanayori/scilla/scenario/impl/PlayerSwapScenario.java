package org.hanayori.scilla.scenario.impl;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.inventory.ItemStack;
import org.hanayori.aster.component.Inject;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.aster.schedule.Schedulers;
import org.hanayori.scilla.api.event.ScillaMinuteEvent;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.game.registry.GameRegistry;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.PlayerUtils;
import org.hanayori.scilla.utils.Utilities;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class PlayerSwapScenario extends Scenario {

    @Inject
    private GameService gameService;

    @Override
    public String getName() {
        return "Player Swap";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.END_PORTAL_FRAME)
                .name("<#74D2ED>" + getName())
                .lore("<gray>Every 5 minutes 2 random player will be swap the location.")
                .build();
    }

    @EventHandler
    public void handleMinute(ScillaMinuteEvent event) {
        GameRegistry registry = gameService.getRegistry();
        int minutes = event.getMinutes();

        if (registry.getPlayers().size() < 2) return;

        if (minutes % 5 == 0) {
            List<UUID> profiles = registry.getAlivePlayers().stream()
                    .filter(uuid -> Bukkit.getPlayer(uuid) != null)
                    .toList();

            if (profiles.size() < 2) return;

            ThreadLocalRandom random = ThreadLocalRandom.current();
            UUID uuid1;
            UUID uuid2;

            do {
                uuid1 = profiles.get(random.nextInt(profiles.size()));
                uuid2 = profiles.get(random.nextInt(profiles.size()));
            } while (uuid1.equals(uuid2));

            Player player1 = Bukkit.getPlayer(uuid1);
            Player player2 = Bukkit.getPlayer(uuid2);

            if (player1 == null || player2 == null) return;

            Location location1 = player1.getLocation();
            Location location2 = player2.getLocation();

            Schedulers.getGlobalScheduler().run(() -> {
                PlayerUtils.teleport(player1, location2);
                PlayerUtils.teleport(player2, location1);
            });

            player1.sendRichMessage(Message.PLAYER_SWAP_PLAYER.replace("<player>", player2.getName()));
            player2.sendRichMessage(Message.PLAYER_SWAP_PLAYER.replace("<player>", player1.getName()));

            Utilities.broadcast(Message.PLAYER_SWAP_BROADCAST
                    .replace("<player1>", player1.getName())
                    .replace("<player2>", player2.getName()));
        }
    }
}
