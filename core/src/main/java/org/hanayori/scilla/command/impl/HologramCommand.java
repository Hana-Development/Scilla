package org.hanayori.scilla.command.impl;

import lombok.RequiredArgsConstructor;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.hanayori.aster.command.CommandActor;
import org.hanayori.aster.command.annotation.Command;
import org.hanayori.aster.command.annotation.CommandPermission;
import org.hanayori.aster.command.annotation.Subcommand;
import org.hanayori.aster.component.Service;
import org.hanayori.scilla.manager.leaderboard.Leaderboard;
import org.hanayori.scilla.manager.leaderboard.LeaderboardService;
import org.hanayori.scilla.utils.Message;

@Service
@RequiredArgsConstructor
@Command({"uhchologram", "uhcholo", "uhcholograms"})
@CommandPermission("scilla.command.hologram")
public class HologramCommand {

    private final LeaderboardService leaderboardService;

    @Command({"uhchologram", "uhcholo", "uhcholograms"})
    public void onHelp(CommandActor actor) {
        actor.reply(Message.CHAT_BAR);
        actor.reply("<#74D2ED>/uhcholo create <leaderboard> <gray>- <white>Create a leaderboard hologram");
        actor.reply("<#74D2ED>/uhcholo delete <leaderboard> <gray>- <white>Delete a leaderboard hologram");
        actor.reply(Message.CHAT_BAR);
    }

    @Subcommand("create")
    public void onCreate(CommandActor actor, Leaderboard leaderboard) {
        Player player = actor.asPlayer();
        Location location = player.getLocation().clone();
        leaderboardService.createOrMoveHologram(leaderboard, location);
        player.sendRichMessage(Message.HOLOGRAM_CREATE.replace("<type>", leaderboard.getDisplayName()));
    }

    @Subcommand("delete")
    public void onDelete(CommandActor actor, Leaderboard leaderboard) {
        Player player = actor.asPlayer();
        leaderboardService.deleteHologram(leaderboard);
        player.sendRichMessage(Message.HOLOGRAM_DELETE.replace("<type>", leaderboard.getDisplayName()));
    }
}
