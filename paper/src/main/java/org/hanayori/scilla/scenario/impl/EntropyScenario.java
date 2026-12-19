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

import java.util.UUID;

public class EntropyScenario extends Scenario {

    @Inject
    private GameService gameService;

    @Override
    public String getName() {
        return "Entropy";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.EXPERIENCE_BOTTLE)
                .name("<#74D2ED>" + getName())
                .lore(
                        "<gray>Every 10 minutes every players will lose 1 level",
                        "<gray>if the player do not have any level they will died.")
                .build();
    }

    @EventHandler
    public void handleMinute(ScillaMinuteEvent event) {
        int minutes = event.getMinutes();

        if (minutes % 10 == 0) {
            for (UUID uuid : gameService.getRegistry().getAlivePlayers()) {
                Player player = Bukkit.getPlayer(uuid);
                if (player != null) {
                    Schedulers.getEntityScheduler(player).execute(() -> drain(player));
                }
            }
        }
    }

    private void drain(Player player) {
        int levels = player.getLevel();

        if (levels > 0) {
            player.setLevel(levels - 1);
            player.sendRichMessage(Message.ENTROPY_LEVEL);
        } else {
            player.setHealth(0);
            player.sendRichMessage(Message.ENTROPY_DEAD);
        }
    }
}
