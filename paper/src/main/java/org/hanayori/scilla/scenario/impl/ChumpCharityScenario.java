package org.hanayori.scilla.scenario.impl;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.inventory.ItemStack;
import org.hanayori.aster.component.Inject;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.aster.schedule.Schedulers;
import org.hanayori.scilla.api.event.ScillaMinuteEvent;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.PlayerUtils;
import org.hanayori.scilla.utils.Utilities;

import java.util.UUID;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class ChumpCharityScenario extends Scenario {

    @Inject
    private GameService gameService;

    @Override
    public String getName() {
        return "Chump Charity";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.OAK_LEAVES)
                .name("<#74D2ED>" + getName())
                .lore("<gray>Every 10 minutes the player with lowest", "<gray>health will be healed.")
                .build();
    }

    @EventHandler
    public void handleMinute(ScillaMinuteEvent event) {
        int minutes = event.getMinutes();

        if (minutes % 10 == 0) {
            Map<Player, CompletableFuture<Double>> healths = new LinkedHashMap<>();
            for (UUID uuid : gameService.getRegistry().getAlivePlayers()) {
                Player player = Bukkit.getPlayer(uuid);
                if (player != null) {
                    healths.put(player, PlayerUtils.read(player, player::getHealth, 0D));
                }
            }

            CompletableFuture.allOf(healths.values().toArray(CompletableFuture[]::new))
                    .thenRun(() -> healths.entrySet().stream()
                            // Dead players, e.g. killed by another scenario this minute, must not be revived.
                            .filter(entry -> entry.getValue().join() > 0)
                            .min(Comparator.comparingDouble(entry -> entry.getValue().join()))
                            .ifPresent(entry -> heal(entry.getKey())));
        }
    }

    private void heal(Player lowest) {
        Schedulers.getEntityScheduler(lowest).execute(() -> PlayerUtils.healPlayer(lowest));
        lowest.sendRichMessage(Message.CHUMP_CHARITY_PLAYER);

        Utilities.broadcast(Message.CHUMP_CHARITY_BROADCAST.replace("<player>", lowest.getName()));
    }
}
