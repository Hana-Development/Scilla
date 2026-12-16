package org.hanayori.scilla.command.impl;

import org.bukkit.entity.Player;
import org.hanayori.aster.command.CommandActor;
import org.hanayori.aster.command.annotation.Command;
import org.hanayori.aster.command.annotation.CommandPermission;
import org.hanayori.aster.component.Service;
import org.hanayori.scilla.provider.menus.staff.InspectMenu;
import org.hanayori.scilla.utils.UHCUtils;

@Service
public class InvseeCommand {

    @Command("invsee")
    @CommandPermission("scilla.command.invsee")
    public void onCommand(CommandActor actor, Player target) {
        Player player = actor.asPlayer();
        if (!UHCUtils.isAlive(player.getUniqueId())) {
            player.sendRichMessage("<red>You must be in spectator mode to use this command.");
            return;
        }

        new InspectMenu(target).open(player);
    }
}
