package org.hanayori.scilla.command.impl;

import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.hanayori.aster.command.CommandActor;
import org.hanayori.aster.command.annotation.Command;
import org.hanayori.aster.command.annotation.CommandPermission;
import org.hanayori.aster.command.annotation.Subcommand;
import org.hanayori.aster.component.Service;
import org.hanayori.scilla.Scilla;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.profile.Profile;
import org.hanayori.scilla.team.Team;
import org.hanayori.scilla.team.TeamService;
import org.hanayori.scilla.profile.ProfileService;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.Permission;
import org.hanayori.scilla.utils.UHCUtils;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Command("scilla")
public class ScillaCommand {

    private final GameService gameService;
    private final TeamService teamService;
    private final ProfileService profileService;

    @Command("scilla")
    public void onHelp(CommandActor actor) {
        actor.reply(" ");
        actor.reply("<green>Scilla <white>version <green>" + Scilla.getInstance().getPluginMeta().getVersion());
        actor.reply("<white>Author: <green>Lotiny");
        actor.reply("<white>Website: <green>https://github.com/Lotiny");
        actor.reply(" ");
    }

    @Subcommand("teaminfo")
    @CommandPermission(Permission.HOST_PERMISSION)
    public void onTeamInfo(CommandActor actor, Player target) {
        Player player = actor.asPlayer();
        Team team = UHCUtils.getTeam(target);
        if (team == null) {
            player.sendRichMessage("<red>" + target.getName() + " is not in a team!");
            return;
        }

        player.sendRichMessage("Team #" + team.getId());
        team.getMembers(false).forEach(uuid -> {
            Player member = Bukkit.getPlayer(uuid);
            if (member != null) {
                player.sendRichMessage("- " + member.getName() + " (" + member.getUniqueId() + ")");
            }
        });
    }

    @Subcommand("listteam")
    @CommandPermission(Permission.HOST_PERMISSION)
    public void onListTeam(CommandActor actor) {
        Player player = actor.asPlayer();
        Map<Integer, Team> teams = teamService.getTeams();

        player.sendRichMessage(Message.CHAT_BAR);
        player.sendRichMessage("<green>Total Team <gray>= <#74D2ED>" + teams.size());
        teams.values().forEach(team -> player.sendRichMessage("<gray>- <dark_green>Team #" + team.getId()));
        player.sendRichMessage(Message.CHAT_BAR);
    }

    @Subcommand("listalive")
    @CommandPermission(Permission.HOST_PERMISSION)
    public void onListAlive(CommandActor actor) {
        Player player = actor.asPlayer();
        List<UUID> players = gameService.getRegistry().getAlivePlayers();

        player.sendRichMessage(Message.CHAT_BAR);
        player.sendRichMessage("<green>Total Alive <gray>= <#74D2ED>" + players.size());
        sendList(player, players);
    }

    @Subcommand("listspec")
    @CommandPermission(Permission.HOST_PERMISSION)
    public void onListSpec(CommandActor actor) {
        Player player = actor.asPlayer();
        List<UUID> players = gameService.getRegistry().getSpectators();

        player.sendRichMessage(Message.CHAT_BAR);
        player.sendRichMessage("<green>Total Spectators <gray>= <#74D2ED>" + players.size());
        sendList(player, players);
    }

    @Subcommand("checkwinner")
    @CommandPermission(Permission.HOST_PERMISSION)
    public void onCheckWinner(CommandActor actor) {
        Player player = actor.asPlayer();
        if (!gameService.checkWinner()) {
            player.sendRichMessage("<red>Game is not ended. Use '/scilla listteam' to check alive teams.");
        }
    }

    private void sendList(Player player, List<UUID> players) {
        players.forEach(uuid -> {
            Player target = Bukkit.getPlayer(uuid);
            if (target == null) {
                Profile profile = profileService.getProfile(uuid);
                player.sendRichMessage("<gray>- <dark_red>" + profile.getName());
            } else {
                player.sendRichMessage("<gray>- <dark_green>" + target.getName());
            }
        });
        player.sendRichMessage(Message.CHAT_BAR);
    }
}
