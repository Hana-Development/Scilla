package org.hanayori.scilla.command.impl.team;

import org.bukkit.entity.Player;
import org.hanayori.aster.command.CommandActor;
import org.hanayori.aster.command.annotation.Command;
import org.hanayori.aster.component.Service;
import org.hanayori.scilla.team.Team;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.UHCUtils;

@Service
public class SendCoordCommand {

    @Command({"sendcoords", "coords", "scs"})
    public void onCommand(CommandActor actor) {
        Player player = actor.asPlayer();
        Team team = UHCUtils.getTeam(player);

        if (team == null) {
            player.sendRichMessage(Message.TEAM_NOT_IN_TEAM);
            return;
        }

        team.sendMessage(Message.TEAM_SEND_COORDS
                .replace("<player>", player.getName())
                .replace("<x>", String.valueOf(player.getLocation().getBlockX()))
                .replace("<y>", String.valueOf(player.getLocation().getBlockY()))
                .replace("<z>", String.valueOf(player.getLocation().getBlockZ())));
    }
}
