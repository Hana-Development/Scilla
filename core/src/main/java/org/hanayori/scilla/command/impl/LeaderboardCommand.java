package org.hanayori.scilla.command.impl;

import org.bukkit.entity.Player;
import org.hanayori.aster.command.CommandActor;
import org.hanayori.aster.command.annotation.Command;
import org.hanayori.aster.component.Service;
import org.hanayori.scilla.provider.menus.user.LeaderboardMenu;

@Service
public class LeaderboardCommand {

    @Command("leaderboards")
    public void onCommand(CommandActor actor) {
        Player player = actor.asPlayer();
        new LeaderboardMenu().open(player);
    }
}
