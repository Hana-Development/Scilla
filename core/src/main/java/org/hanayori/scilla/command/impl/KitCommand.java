package org.hanayori.scilla.command.impl;

import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.hanayori.aster.command.CommandActor;
import org.hanayori.aster.command.annotation.Command;
import org.hanayori.aster.command.annotation.CommandPermission;
import org.hanayori.aster.command.annotation.Subcommand;
import org.hanayori.aster.component.Service;
import org.hanayori.scilla.kit.Kit;
import org.hanayori.scilla.kit.KitService;
import org.hanayori.scilla.provider.menus.user.KitMenu;
import org.hanayori.scilla.utils.Message;

@Service
@RequiredArgsConstructor
@Command("kit")
@CommandPermission("scilla.command.kit")
public class KitCommand {

    private final KitService kitService;

    @Command("kit")
    public void onHelp(CommandActor actor) {
        actor.reply(Message.CHAT_BAR);
        actor.reply("<#74D2ED>/kit gui <gray>- <white>Open Kit gui");
        actor.reply("<#74D2ED>/kit default <id> <gray>- <white>Set the kit to default kit");
        actor.reply(Message.CHAT_BAR);
    }

    @Subcommand("gui")
    public void onGui(CommandActor actor) {
        Player player = actor.asPlayer();
        new KitMenu().open(player);
    }

    @Subcommand("default")
    public void onDefault(CommandActor actor, int id) {
        Kit kit = kitService.getKit(id);
        if (kit == null) {
            actor.reply("<red>This kit doesn't exist.");
            return;
        }

        kitService.setDefaultKit(id);
        actor.reply("<green>Successfully set default kit to Kit #" + id);
    }
}
