package org.hanayori.scilla.command.impl.team;

import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.hanayori.aster.command.CommandActor;
import org.hanayori.aster.command.annotation.Command;
import org.hanayori.aster.command.annotation.Optional;
import org.hanayori.aster.component.Service;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.metadata.MetaStorage;
import org.hanayori.scilla.team.Team;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.Metadata;
import org.hanayori.scilla.utils.TeamEx;
import org.hanayori.scilla.utils.UHCUtils;

@Service
@RequiredArgsConstructor
public class TeamChatCommand {

    private final GameService gameService;

    @Command({"teamchat", "tc", "partychat", "pc"})
    public void onCommand(CommandActor actor, @Optional String message) {
        Player player = actor.asPlayer();
        if (gameService.getGame().getSetting().getTeamSize() == 1) {
            player.sendRichMessage(Message.TEAM_DISABLED);
            return;
        }

        Team team = UHCUtils.getTeam(player);
        if (team == null) {
            player.sendRichMessage(Message.TEAM_NOT_IN_TEAM);
            return;
        }

        if (message != null && !message.isEmpty()) {
            team.sendMessage(message);
            return;
        }

        MetaStorage meta = Metadata.provideForPlayer(player);
        boolean isTeamChat = meta.getOrDefault(TeamEx.TEAM_CHAT, false);
        meta.put(TeamEx.TEAM_CHAT, !isTeamChat);
        if (isTeamChat) {
            player.sendRichMessage(Message.TEAM_TOGGLE_TEAMCHAT_DISABLED);
        } else {
            player.sendRichMessage(Message.TEAM_TOGGLE_TEAMCHAT_ENABLED);
        }
    }
}
