package org.hanayori.scilla.command.impl;

import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.hanayori.aster.command.CommandActor;
import org.hanayori.aster.command.annotation.Command;
import org.hanayori.aster.command.annotation.CommandPermission;
import org.hanayori.aster.command.annotation.Subcommand;
import org.hanayori.aster.component.Service;
import org.hanayori.scilla.config.impl.PracticeConfig;
import org.hanayori.scilla.practice.PracticeService;
import org.hanayori.scilla.utils.Message;

@Service
@RequiredArgsConstructor
@Command({"practice", "prac"})
public class PracticeCommand {

    private final PracticeService practiceService;
    private final PracticeConfig practiceConfig;

    @Command({"practice", "prac"})
    public void onCommand(CommandActor actor) {
        Player player = actor.asPlayer();
        if (practiceService.isInPractice(player)) {
            practiceService.leave(player);
        } else {
            practiceService.join(player);
        }
    }

    @Subcommand("help")
    @CommandPermission("scilla.command.practice")
    public void onHelp(CommandActor actor) {
        actor.reply(Message.CHAT_BAR);
        actor.reply("<#74D2ED>/practice toggle <gray>- <white>Toggle enable/disable practice arena");
        actor.reply("<#74D2ED>/practice help <gray>- <white>Show this page");
        actor.reply("<#74D2ED>/practice setmax <number> <gray>- <white>Set practice's max slot");
        actor.reply("<#74D2ED>/practice setkit <gray>- <white>Set practice's kit");
        actor.reply("<#74D2ED>/practice setlocation <gray>- <white>Set practice's location");
        actor.reply(Message.CHAT_BAR);
    }

    @Subcommand("setlocation")
    @CommandPermission("scilla.command.practice")
    public void onSetLocation(CommandActor actor) {
        Player player = actor.asPlayer();
        practiceConfig.setLocation(player.getLocation().clone());
        practiceConfig.save();
        player.sendRichMessage(Message.PRACTICE_SET_LOCATION);
    }

    @Subcommand("setkit")
    @CommandPermission("scilla.command.practice")
    public void onSetKit(CommandActor actor) {
        Player player = actor.asPlayer();
        practiceConfig.getKit().setArmors(player.getInventory().getArmorContents());
        practiceConfig.getKit().setItems(player.getInventory().getContents());
        practiceConfig.save();

        player.sendRichMessage(Message.PRACTICE_SET_KIT);
    }

    @Subcommand("setmax")
    @CommandPermission("scilla.command.practice")
    public void onSetMax(CommandActor actor, int amount) {
        practiceService.setMaxPlayers(amount);
        actor.reply("<#74D2ED>" + Message.PRACTICE_SET_MAX_PLAYERS.replace("<amount>", String.valueOf(amount)));
    }

    @Subcommand("toggle")
    @CommandPermission("scilla.command.practice")
    public void onToggle(CommandActor actor) {
        practiceService.setOpened(!practiceService.isOpened(), actor.sender());
    }
}
