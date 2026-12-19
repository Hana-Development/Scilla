package org.hanayori.scilla.command.impl;

import lombok.RequiredArgsConstructor;
import org.hanayori.aster.command.CommandActor;
import org.hanayori.aster.command.annotation.Command;
import org.hanayori.aster.command.annotation.CommandPermission;
import org.hanayori.aster.command.annotation.Subcommand;
import org.hanayori.aster.component.Service;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.game.registry.GameRegistry;
import org.hanayori.scilla.utils.Message;

@Service
@RequiredArgsConstructor
@Command("chat")
@CommandPermission("scilla.command.chat")
public class ChatCommand {

    private final GameService gameService;

    @Subcommand("mute")
    public void onMuteChat(CommandActor actor) {
        GameRegistry registry = gameService.getRegistry();
        boolean isChatMuted = registry.isChatMuted();

        if (isChatMuted) {
            actor.reply("<red>" + Message.CHAT_ALREADY_MUTE);
        } else {
            actor.reply("<#74D2ED>" + Message.CHAT_MUTE);
            registry.setChatMuted(true);
        }
    }

    @Subcommand("unmute")
    public void onUnMuteChat(CommandActor actor) {
        GameRegistry registry = gameService.getRegistry();
        boolean isChatMuted = registry.isChatMuted();

        if (!isChatMuted) {
            actor.reply("<red>" + Message.CHAT_ALREADY_UNMUTE);
        } else {
            actor.reply("<#74D2ED>" + Message.CHAT_UNMUTE);
            registry.setChatMuted(false);
        }
    }
}
