package org.hanayori.scilla.command.impl;

import lombok.RequiredArgsConstructor;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.hanayori.aster.command.CommandActor;
import org.hanayori.aster.command.annotation.Command;
import org.hanayori.aster.component.Service;
import org.hanayori.scilla.profile.ProfileRepository;
import org.hanayori.scilla.profile.ProfileService;
import org.hanayori.scilla.provider.dialogs.LeaderboardDialog;

@Service
@RequiredArgsConstructor
public class LeaderboardCommand {

    private final ProfileRepository profileRepository;
    private final ProfileService profileService;

    @Command({"leaderboard", "leaderboards"})
    public void onCommand(CommandActor actor) {
        Player player = actor.asPlayer();
        LeaderboardDialog.openCategories(player, this.profileRepository, this.profileService);
        player.playSound(player, Sound.BLOCK_NOTE_BLOCK_BIT, 1F, 1F);
    }
}
