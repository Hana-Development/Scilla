package org.hanayori.scilla.command.impl;

import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.hanayori.aster.command.CommandActor;
import org.hanayori.aster.command.annotation.Command;
import org.hanayori.aster.command.annotation.CommandPermission;
import org.hanayori.aster.component.Service;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.game.GameState;
import org.hanayori.scilla.provider.menus.staff.DisqualifyMenu;
import org.hanayori.scilla.utils.Message;

@Service
@RequiredArgsConstructor
public class DisqualifyCommand {

    private final GameService gameService;

    @Command("disqualify")
    @CommandPermission("scilla.command.disqualify")
    public void onCommand(CommandActor actor) {
        Player player = actor.asPlayer();
        if (gameService.getRegistry().getState() != GameState.INGAME) {
            player.sendRichMessage(Message.WRONG_STATE);
            return;
        }

        new DisqualifyMenu().open(player);
    }
}
