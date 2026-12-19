package org.hanayori.scilla.scenario.impl;

import org.bukkit.Material;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.aster.schedule.Schedulers;
import org.hanayori.scilla.api.event.ScillaPlayerScatterEvent;
import org.hanayori.scilla.scenario.Scenario;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;

public class SecretHealthScenario extends Scenario {

    @Override
    public String getName() {
        return "Secret Health";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.TRIPWIRE_HOOK)
                .name("<#74D2ED>" + getName())
                .lore("<gray>You cannot see other player health.")
                .build();
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void handlePlayerScatter(ScillaPlayerScatterEvent event) {
        Player player = event.getPlayer();

        Schedulers.getGlobalScheduler().execute(() -> {
            Scoreboard scoreboard = player.getScoreboard();
            Objective objective = scoreboard.getObjective(DisplaySlot.BELOW_NAME);
            if (objective == null) return;

            objective.unregister();
        });
    }
}
