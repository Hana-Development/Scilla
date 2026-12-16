package org.hanayori.scilla.command.impl;

import org.bukkit.entity.Player;
import org.hanayori.aster.command.CommandActor;
import org.hanayori.aster.command.annotation.Command;
import org.hanayori.aster.command.annotation.Default;
import org.hanayori.aster.component.Service;
import org.hanayori.scilla.profile.Profile;
import org.hanayori.scilla.provider.menus.user.StatsMenu;

@Service
public class StatCommand {

    @Command({"stats", "elo"})
    public void onCommand(CommandActor actor, @Default("self") Profile target) {
        Player player = actor.asPlayer();
        new StatsMenu(target).open(player);
    }
}
