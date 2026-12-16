package org.hanayori.scilla.command.impl;

import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.permissions.PermissionAttachmentInfo;
import org.hanayori.aster.command.CommandActor;
import org.hanayori.aster.command.annotation.Command;
import org.hanayori.aster.command.annotation.CommandPermission;
import org.hanayori.aster.component.Service;
import org.hanayori.aster.schedule.Schedulers;
import org.hanayori.aster.util.NumberUtil;
import org.hanayori.aster.util.PlayerUtil;
import org.hanayori.scilla.api.event.ScillaPlayerScatterEvent;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.game.registry.GameRegistry;
import org.hanayori.scilla.team.Team;
import org.hanayori.scilla.team.TeamService;
import org.hanayori.scilla.utils.KeyEx;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.Metadata;
import org.hanayori.scilla.utils.Permission;
import org.hanayori.scilla.utils.Snapshot;
import org.hanayori.scilla.utils.UHCUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RescatterCommand {

    private final GameService gameService;
    private final TeamService teamService;

    private final Map<UUID, Integer> usages = new HashMap<>();

    @Command("rescatter")
    @CommandPermission("scilla.command.rescatter")
    public void onCommand(CommandActor actor) {
        Player player = actor.asPlayer();
        GameRegistry registry = gameService.getRegistry();
        UUID uuid = player.getUniqueId();
        Snapshot snapshot = Metadata.provideForPlayer(uuid).getOrNull(KeyEx.SNAPSHOT_KEY);

        if (UHCUtils.isAlive(uuid) || registry.isPvpEnabled() || snapshot == null) {
            player.sendRichMessage(Message.RE_SCATTER_CANT);
            return;
        }

        Team team = snapshot.getTeam();
        int teamSize = gameService.getGame().getSetting().getTeamSize();

        if (teamSize > 1 && team.getMembers(true).size() >= teamSize) {
            player.sendRichMessage(Message.RE_SCATTER_CANT);
            return;
        }

        int limit = this.getLimit(player);
        int usage = usages.getOrDefault(uuid, 0);
        if (usage >= limit) {
            player.sendRichMessage(Message.RE_SCATTER_LIMITED.replace("<amount>", String.valueOf(limit)));
            return;
        }

        teamService.getTeams().putIfAbsent(team.getId(), team);

        player.setGameMode(GameMode.SURVIVAL);
        if (!UHCUtils.isAlive(uuid)) {
            registry.getPlayers().replace(uuid, true);
        }
        Metadata.provideForPlayer(uuid).remove(KeyEx.SNAPSHOT_KEY);

        usages.put(uuid, usage + 1);
        gameService.teleportToRandomLocation(
                player, gameService.getGame().getSetting().getBorderSize());
        PlayerUtil.reset(player);
        UHCUtils.giveStarterItem(player);

        Schedulers.getGlobalScheduler()
                .run(() -> Bukkit.getPluginManager().callEvent(new ScillaPlayerScatterEvent(player, true)));

        player.sendRichMessage(Message.RE_SCATTER_DONE.replace("<amount>", String.valueOf(limit - usage - 1)));
    }

    private int getLimit(Player player) {
        if (player.hasPermission(Permission.RESCATTER_USAGE + "*")) {
            return Integer.MAX_VALUE;
        }

        int usage = 1;
        for (PermissionAttachmentInfo info : player.getEffectivePermissions()) {
            String perm = info.getPermission();

            if (perm.startsWith(Permission.RESCATTER_USAGE)) {
                String suffix = perm.substring((Permission.RESCATTER_USAGE).length());
                if (NumberUtil.isNumber(suffix)) {
                    try {
                        usage = Integer.parseInt(suffix);
                        break;
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        }

        return usage;
    }
}
