package org.hanayori.scilla.command.parameters;

import lombok.RequiredArgsConstructor;
import org.bukkit.command.CommandSender;
import org.hanayori.aster.command.CommandException;
import org.hanayori.aster.command.ParameterType;
import org.hanayori.aster.component.Service;
import org.hanayori.scilla.profile.StatType;
import org.hanayori.scilla.manager.leaderboard.Leaderboard;
import org.hanayori.scilla.manager.leaderboard.LeaderboardService;

import java.util.Collection;

@Service
@RequiredArgsConstructor
public class LeaderboardArgTransformer implements ParameterType<Leaderboard> {

    private final LeaderboardService leaderboardService;

    @Override
    public Leaderboard parse(CommandSender sender, String input) {
        StatType statType = StatType.get(input);
        if (statType == null) {
            throw new CommandException("No leaderboard with the name " + input + " found.");
        }

        return leaderboardService.getLeaderboardMap().get(statType);
    }

    @Override
    public Collection<String> suggest(CommandSender sender) {
        return leaderboardService.getLeaderboardMap().values().stream()
                .map(Leaderboard::getData)
                .toList();
    }
}
