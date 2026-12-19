package org.hanayori.scilla.command.impl;

import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.hanayori.aster.command.CommandActor;
import org.hanayori.aster.command.annotation.Command;
import org.hanayori.aster.command.annotation.CommandPermission;
import org.hanayori.aster.command.annotation.Subcommand;
import org.hanayori.aster.component.Service;
import org.hanayori.scilla.profile.Profile;
import org.hanayori.scilla.profile.StatType;
import org.hanayori.scilla.profile.Stats;
import org.hanayori.scilla.profile.ProfileService;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.Utilities;

@Service
@RequiredArgsConstructor
@Command("data")
@CommandPermission("scilla.command.data")
public class DataCommand {

    private final ProfileService profileService;

    @Command("data")
    public void onHelp(CommandActor actor) {
        actor.reply(Message.CHAT_BAR);
        actor.reply("<#74D2ED>/data wipe <gray>- <white>Reset all players data");
        actor.reply("<#74D2ED>/data reset <player> <gray>- <white>Reset player data");
        actor.reply("<#74D2ED>/data add <player> <data> <amount> <gray>- <white>Add player data");
        actor.reply("<#74D2ED>/data remove <player> <data> <amount> <gray>- <white>Remove player data");
        actor.reply("<#74D2ED>/data set <player> <data> <amount> <gray>- <white>Set player data");
        actor.reply(Message.CHAT_BAR);
    }

    @Subcommand("wipe")
    public void onWipe(CommandActor actor) {
        profileService.wipeAll();
        actor.reply("<#74D2ED>All player data has been dropped.");
    }

    @Subcommand("reset")
    public void onReset(CommandActor actor, Profile target) {
        profileService.reset(target);
        actor.reply("<#74D2ED>" + Message.DATA_RESET.replace("<player>", target.getName()));
    }

    @Subcommand("add")
    public void onAdd(CommandActor actor, Profile target, StatType statType, int amount) {
        Stats stats = target.getStats(statType);
        stats.increase(amount);
        actor.reply("<#74D2ED>" + Message.DATA_INCREASED
                .replace("<player>", target.getName())
                .replace("<data>", Utilities.getFormattedName(statType.name()))
                .replace("<amount>", String.valueOf(amount)));

        Player player = Bukkit.getPlayer(target.getUniqueId());
        if (player == null) {
            profileService.save(target);
        }
    }

    @Subcommand("remove")
    public void onRemove(CommandActor actor, Profile target, StatType statType, int amount) {
        Stats stats = target.getStats(statType);
        stats.decrease(amount);
        actor.reply("<#74D2ED>" + Message.DATA_DECREASED
                .replace("<player>", target.getName())
                .replace("<data>", Utilities.getFormattedName(statType.name()))
                .replace("<amount>", String.valueOf(amount)));

        Player player = Bukkit.getPlayer(target.getUniqueId());
        if (player == null) {
            profileService.save(target);
        }
    }

    @Subcommand("set")
    public void onSet(CommandActor actor, Profile target, StatType statType, int amount) {
        Stats stats = target.getStats(statType);
        stats.setAmount(amount);
        actor.reply("<#74D2ED>" + Message.DATA_SET
                .replace("<player>", target.getName())
                .replace("<data>", Utilities.getFormattedName(statType.name()))
                .replace("<amount>", String.valueOf(amount)));

        Player player = Bukkit.getPlayer(target.getUniqueId());
        if (player == null) {
            profileService.save(target);
        }
    }
}
