package org.hanayori.scilla.command.impl;

import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.hanayori.aster.command.CommandActor;
import org.hanayori.aster.command.annotation.Command;
import org.hanayori.aster.component.Service;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.game.GameState;
import org.hanayori.scilla.scenario.ScenarioService;
import org.hanayori.scilla.team.Team;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.TeamEx;
import org.hanayori.scilla.utils.UHCUtils;

@Service
@RequiredArgsConstructor
public class BackpackCommand {

    private final GameService gameService;
    private final ScenarioService scenarioService;

    @Command({"backpack", "bp"})
    public void onCommand(CommandActor actor) {
        Player player = actor.asPlayer();
        if (!scenarioService.isEnabled("Backpacks")) {
            player.sendRichMessage(Message.SCENARIO_NOT_ENABLED.replace("<scenario>", "Backpacks"));
            return;
        }

        if (gameService.getRegistry().getState() != GameState.INGAME) {
            player.sendRichMessage(Message.WRONG_STATE);
            return;
        }

        Team team = UHCUtils.getTeam(player);
        if (team == null) {
            player.sendRichMessage(Message.TEAM_NOT_IN_TEAM);
            return;
        }

        player.openInventory(team.getStorage().getOrThrow(TeamEx.TEAM_INVENTORY));
    }
}
