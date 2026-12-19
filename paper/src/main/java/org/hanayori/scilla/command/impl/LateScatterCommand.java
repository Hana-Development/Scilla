package org.hanayori.scilla.command.impl;

import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.hanayori.aster.command.annotation.Command;
import org.hanayori.aster.command.annotation.Default;
import org.hanayori.aster.component.Service;
import org.hanayori.aster.schedule.Schedulers;
import org.hanayori.aster.util.PlayerUtil;
import org.hanayori.scilla.api.event.ScillaPlayerScatterEvent;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.game.GameState;
import org.hanayori.scilla.game.registry.GameRegistry;
import org.hanayori.scilla.scenario.ScenarioService;
import org.hanayori.scilla.team.Team;
import org.hanayori.scilla.team.TeamService;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.Permission;
import org.hanayori.scilla.utils.UHCUtils;
import org.hanayori.scilla.utils.Tasks;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LateScatterCommand {

    private final GameService gameService;
    private final TeamService teamService;
    private final ScenarioService scenarioService;

    @Command("latescatter")
    public void onCommand(Player player, @Default("self") Player target) {
        GameRegistry registry = gameService.getRegistry();
        if (!GameState.INGAME.equals(registry.getState())) {
            player.sendRichMessage(Message.WRONG_STATE);
            return;
        }

        if (!gameService.getGame().getSetting().isLateScatter()) {
            player.sendRichMessage(Message.LATE_SCATTER_DISABLED);
            return;
        }

        UUID uuid = target.getUniqueId();
        if (UHCUtils.isAlive(uuid)
                || registry.getPlayers().containsKey(uuid)
                || (player != target && !player.hasPermission(Permission.LATE_SCATTER_OTHER))
                || (gameService.getRegistry().isPvpEnabled()
                        && !player.hasPermission(Permission.LATE_SCATTER_BYPASS))) {
            player.sendRichMessage(Message.LATE_SCATTER_CANT);
            return;
        }

        registry.getPlayers().put(uuid, true);
        Tasks.onEntity(target, () -> {
            PlayerUtil.reset(target);
            target.setGameMode(GameMode.SURVIVAL);
            UHCUtils.giveStarterItem(target);
        });
        Schedulers.getEntityScheduler(target)
                .run(() -> Bukkit.getPluginManager().callEvent(new ScillaPlayerScatterEvent(target, true)));
        if (scenarioService.isEnabled("Red vs Blue")) {
            Team team0 = teamService.getTeams().get(0);
            Team team1 = teamService.getTeams().get(1);

            Team smallerTeam =
                    team0.getMembers(true).size() > team1.getMembers(true).size() ? team1 : team0;
            smallerTeam.addMember(target);
        } else {
            Team team = UHCUtils.getTeam(target);
            if (team == null) {
                teamService.createTeam(target);
            } else {
                teamService.getTeams().put(team.getId(), team);
            }
        }

        gameService.teleportToRandomLocation(
                target, gameService.getGame().getSetting().getBorderSize());
    }
}
