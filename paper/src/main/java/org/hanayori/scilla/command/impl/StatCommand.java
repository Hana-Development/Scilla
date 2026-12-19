package org.hanayori.scilla.command.impl;

import org.bukkit.entity.Player;
import org.hanayori.aster.command.annotation.Command;
import org.hanayori.aster.command.annotation.Default;
import org.hanayori.aster.component.Service;
import org.hanayori.scilla.profile.Profile;
import org.hanayori.scilla.ui.dialog.StatsDialog;

@Service
public class StatCommand {

    @Command({"stats", "elo"})
    public void onCommand(Player player, @Default("self") Profile target) {
        StatsDialog.open(player, target);
    }
}
