package org.hanayori.scilla.command.impl;

import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.hanayori.aster.command.annotation.Command;
import org.hanayori.aster.command.annotation.Default;
import org.hanayori.aster.component.Service;
import org.hanayori.aster.schedule.Schedulers;
import org.hanayori.scilla.scenario.ScenarioService;
import org.hanayori.scilla.utils.Message;

@Service
@RequiredArgsConstructor
public class HealthCommand {

    private final ScenarioService scenarioService;

    @Command({"health", "hp", "h"})
    public void onCommand(Player player, @Default("self") Player target) {
        if (scenarioService.isEnabled("Secret Health")) {
            player.sendRichMessage(Message.SCENARIO_BLOCK_ACTION.replace("<scenario>", "Secret Health"));
            return;
        }

        sendHealth(player, target);
    }

    private void sendHealth(Player player, Player target) {
        Schedulers.getEntityScheduler(target).execute(() -> player.sendRichMessage(Message.HEALTH
                .replace("<target>", target.getName())
                .replace("<health>", String.valueOf(Math.round(target.getHealth())))));
    }
}
