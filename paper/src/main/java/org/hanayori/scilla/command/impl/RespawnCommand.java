package org.hanayori.scilla.command.impl;

import org.hanayori.aster.schedule.Schedulers;
import org.hanayori.scilla.game.UHCPlayer;
import lombok.RequiredArgsConstructor;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.hanayori.aster.command.annotation.Command;
import org.hanayori.aster.command.annotation.CommandPermission;
import org.hanayori.aster.component.Service;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.game.GameState;
import org.hanayori.scilla.game.registry.GameRegistry;
import org.hanayori.scilla.profile.Profile;
import org.hanayori.scilla.profile.StatType;
import org.hanayori.scilla.team.Team;
import org.hanayori.scilla.team.TeamService;
import org.hanayori.scilla.profile.ProfileService;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.PlayerUtils;
import org.hanayori.scilla.game.Snapshot;
import org.hanayori.scilla.utils.UHCUtils;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RespawnCommand {

    private final GameService gameService;
    private final TeamService teamService;
    private final ProfileService profileService;

    @Command({"respawn", "revive"})
    @CommandPermission("scilla.command.respawn")
    public void onRespawn(Player player, Player target) {
        handleRespawn(player, target);
    }

    private void handleRespawn(Player player, Player target) {
        GameRegistry registry = gameService.getRegistry();
        if (registry.getState() != GameState.INGAME) {
            player.sendRichMessage(Message.WRONG_STATE);
            return;
        }

        UUID targetUuid = target.getUniqueId();
        Profile targetProfile = profileService.getProfile(targetUuid);
        Snapshot snapshot = UHCPlayer.of(targetUuid).getSnapshot();
        if (snapshot == null || UHCUtils.isAlive(targetUuid)) {
            player.sendRichMessage(Message.RESPAWN_CANT);
            return;
        }

        Team team = snapshot.getTeam();
        int teamSize = gameService.getGame().getSetting().getTeamSize();
        if (teamSize > 1 && team.getMembers(true).size() >= teamSize) {
            player.sendRichMessage(Message.RESPAWN_CANT);
            return;
        }

        teamService.getTeams().putIfAbsent(team.getId(), team);

        if (!UHCUtils.isAlive(targetUuid)) {
            registry.getPlayers().replace(targetUuid, true);
        }
        targetProfile.getStats(StatType.DEATHS).decrease();

        int elo = snapshot.getElo();
        if (elo != 0) {
            targetProfile.getStats(StatType.ELO).increase(elo);
        }

        Schedulers.getEntityScheduler(target).execute(() -> {
            target.setGameMode(GameMode.SURVIVAL);
            PlayerUtils.setMaxHealth(target, snapshot.getMaxHealth());
            PlayerUtils.healPlayer(target);
            target.getInventory().setContents(snapshot.getItems());
            target.getInventory().setArmorContents(snapshot.getArmors());
            target.setLevel(snapshot.getLevel());
            // Last: on Canvas the player can leave this region as soon as the teleport starts.
            target.teleportAsync(snapshot.getLocation());
        });

        player.sendRichMessage(Message.RESPAWN_DONE.replace("<player>", target.getName()));
    }
}
