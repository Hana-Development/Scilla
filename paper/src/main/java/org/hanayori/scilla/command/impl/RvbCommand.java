package org.hanayori.scilla.command.impl;

import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.hanayori.aster.command.CommandActor;
import org.hanayori.aster.command.annotation.Command;
import org.hanayori.aster.command.annotation.CommandPermission;
import org.hanayori.aster.command.annotation.Subcommand;
import org.hanayori.aster.component.Service;
import org.hanayori.scilla.scenario.ScenarioService;
import org.hanayori.scilla.team.Team;
import org.hanayori.scilla.team.TeamService;
import org.hanayori.scilla.utils.Message;

@Service
@RequiredArgsConstructor
@Command("rvb")
@CommandPermission("scilla.command.rvb")
public class RvbCommand {

    private static final String RED_VS_BLUE = "Red vs Blue";
    private static final String SCENARIO_PLACEHOLDER = "<scenario>";
    private final TeamService teamService;
    private final ScenarioService scenarioService;
    private String redCaptainName = "None";
    private String blueCaptainName = "None";

    @Command("rvb")
    public void onHelp(CommandActor actor) {
        actor.reply(Message.CHAT_BAR);
        actor.reply("<#74D2ED>/rvb red <player> <gray>- <white>Assign a player to be the red team captain");
        actor.reply("<#74D2ED>/rvb blue <player> <gray>- <white>Assign a player to be the blue team captain");
        actor.reply("<#74D2ED>/rvb reset <gray>- <white>Reset the team captains");
        actor.reply("<#74D2ED>/rvb info <gray>- <white>Get information about the team captains");
        actor.reply(Message.CHAT_BAR);
    }

    @Subcommand("red")
    public void onRed(CommandActor actor, Player player) {
        if (!scenarioService.isEnabled(RED_VS_BLUE)) {
            actor.reply("<red>" + Message.SCENARIO_NOT_ENABLED.replace(SCENARIO_PLACEHOLDER, RED_VS_BLUE));
            return;
        }

        Team redTeam = teamService.createTeam(0, player);
        if (redTeam == null) {
            actor.reply("<red>" + Message.RVB_ALREADY_HAVE_CAPTAIN_RED);
            return;
        }

        redCaptainName = player.getName();
        actor.reply("<#74D2ED>" + Message.RVB_ASSIGN_CAPTAIN_RED.replace("<player>", player.getName()));
    }

    @Subcommand("blue")
    public void onBlue(CommandActor actor, Player player) {
        if (!scenarioService.isEnabled(RED_VS_BLUE)) {
            actor.reply("<red>" + Message.SCENARIO_NOT_ENABLED.replace(SCENARIO_PLACEHOLDER, RED_VS_BLUE));
            return;
        }

        Team blueTeam = teamService.createTeam(1, player);
        if (blueTeam == null) {
            actor.reply("<red>" + Message.RVB_ALREADY_HAVE_CAPTAIN_BLUE);
            return;
        }

        blueCaptainName = player.getName();
        actor.reply("<#74D2ED>" + Message.RVB_ASSIGN_CAPTAIN_BLUE.replace("<player>", player.getName()));
    }

    @Subcommand("reset")
    public void onRemove(CommandActor actor) {
        if (!scenarioService.isEnabled(RED_VS_BLUE)) {
            actor.reply("<red>" + Message.SCENARIO_NOT_ENABLED.replace(SCENARIO_PLACEHOLDER, RED_VS_BLUE));
            return;
        }

        teamService.getTeams().values().forEach(teamService::deleteTeam);
        redCaptainName = "None";
        blueCaptainName = "None";
        actor.reply("<#74D2ED>" + Message.RVB_RESET_CAPTAINS);
    }

    @Subcommand("info")
    public void onInfo(CommandActor actor) {
        if (!scenarioService.isEnabled(RED_VS_BLUE)) {
            actor.reply("<red>" + Message.SCENARIO_NOT_ENABLED.replace(SCENARIO_PLACEHOLDER, RED_VS_BLUE));
            return;
        }

        actor.reply(Message.CHAT_BAR);
        actor.reply("<#74D2ED>Red Team Captain: <white>" + redCaptainName);
        actor.reply("<#74D2ED>Blue Team Captain: <white>" + blueCaptainName);
        actor.reply(Message.CHAT_BAR);
    }
}
