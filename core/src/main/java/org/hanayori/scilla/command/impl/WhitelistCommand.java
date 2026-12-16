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

import java.util.List;

@Service
@RequiredArgsConstructor
@Command({"whitelist", "wl"})
@CommandPermission("scilla.command.whitelist")
public class WhitelistCommand {

    private final GameService gameService;

    @Command({"whitelist", "wl"})
    public void onHelp(CommandActor actor) {
        actor.reply(Message.CHAT_BAR);
        actor.reply("<#74D2ED>/wl add <player> <gray>- <white>Add player to whitelist");
        actor.reply("<#74D2ED>/wl remove <player> <gray>- <white>Remove player from whitelist");
        actor.reply("<#74D2ED>/wl toggle <gray>- <white>Toggle enable/disable whitelist");
        actor.reply("<#74D2ED>/wl list <gray>- <white>List all whitelisted players");
        actor.reply(Message.CHAT_BAR);
    }

    @Subcommand("add")
    public void onAdd(CommandActor actor, String target) {
        List<String> whitelistPlayers = gameService.getRegistry().getWhitelistPlayers();
        if (whitelistPlayers.contains(target)) {
            actor.reply("<#74D2ED>" + Message.WHITELIST_PLAYER_ALREADY_WHITELISTED.replace("<player>", target));
        } else {
            whitelistPlayers.add(target);
            actor.reply("<#74D2ED>" + Message.WHITELIST_ADD.replace("<player>", target));
        }
    }

    @Subcommand("remove")
    public void onRemove(CommandActor actor, String target) {
        List<String> whitelistPlayers = gameService.getRegistry().getWhitelistPlayers();
        if (whitelistPlayers.remove(target)) {
            actor.reply("<#74D2ED>" + Message.WHITELIST_REMOVE.replace("<player>", target));
        } else {
            actor.reply("<#74D2ED>" + Message.WHITELIST_PLAYER_NOT_WHITELISTED.replace("<player>", target));
        }
    }

    @Subcommand("toggle")
    public void onToggle(CommandActor actor) {
        GameRegistry registry = gameService.getRegistry();
        registry.setWhitelist(actor.sender(), !registry.isWhitelist());
    }

    @Subcommand("list")
    public void onList(CommandActor actor) {
        List<String> whitelistPlayers = gameService.getRegistry().getWhitelistPlayers();
        if (whitelistPlayers.isEmpty()) {
            actor.reply("<#74D2ED>" + Message.WHITELIST_EMPTY);
        } else {
            StringBuilder message = new StringBuilder();
            message.append(" \n");
            message.append(" <#74D2ED>Whitelisted Players<white>:\n");
            for (String wlPlayer : whitelistPlayers) {
                message.append("<gray>- <#607B89>").append(wlPlayer).append("\n");
            }
            message.append(" \n");

            actor.reply("<#74D2ED>" + message);
        }
    }
}
