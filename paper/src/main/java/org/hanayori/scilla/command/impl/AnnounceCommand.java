package org.hanayori.scilla.command.impl;

import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.hanayori.aster.command.CommandActor;
import org.hanayori.aster.command.annotation.Command;
import org.hanayori.aster.command.annotation.CommandPermission;
import org.hanayori.aster.component.Service;
import org.hanayori.scilla.announce.AnnounceService;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.game.GameState;
import org.hanayori.scilla.utils.Message;

@Service
@RequiredArgsConstructor
public class AnnounceCommand {

    private final AnnounceService announceService;
    private final GameService gameService;

    @Command("announce")
    @CommandPermission("scilla.command.announce")
    public void onCommand(CommandActor actor) {
        Player player = actor.asPlayer();
        GameState state = gameService.getRegistry().getState();
        // Nobody can log in during these states.
        if (state == GameState.SCATTERING || state == GameState.ENDING) {
            actor.reply(Message.WRONG_STATE);
            return;
        }

        long remaining = announceService.getRemainingCooldown();
        if (remaining > 0) {
            actor.reply(Message.ANNOUNCE_COOLDOWN.replace("<seconds>", String.valueOf((remaining + 999L) / 1000L)));
            return;
        }

        announceService.announce(player).exceptionally(error -> {
            actor.reply(Message.ANNOUNCE_NO_PROXY);
            return null;
        });
    }
}
