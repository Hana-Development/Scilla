package org.hanayori.scilla.command.impl;

import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.hanayori.aster.command.CommandActor;
import org.hanayori.aster.command.CooldownHandle;
import org.hanayori.aster.command.annotation.Command;
import org.hanayori.aster.command.annotation.CommandPermission;
import org.hanayori.aster.command.annotation.Cooldown;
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
    public void onCommand(CommandActor actor, @Cooldown(30) CooldownHandle cooldown) {
        Player player = actor.asPlayer();
        GameState state = gameService.getRegistry().getState();
        // Nobody can log in during these states.
        if (state == GameState.SCATTERING || state == GameState.ENDING) {
            actor.reply(Message.WRONG_STATE);
            return;
        }

        cooldown.requireNotOnCooldown();
        cooldown.cooldown();
        announceService.announce(player).exceptionally(error -> {
            cooldown.removeCooldown();
            actor.reply(Message.ANNOUNCE_NO_PROXY);
            return null;
        });
    }
}
