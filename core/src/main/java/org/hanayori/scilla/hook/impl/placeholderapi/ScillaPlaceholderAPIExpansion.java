package org.hanayori.scilla.hook.impl.placeholderapi;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.hanayori.aster.component.Inject;
import org.hanayori.scilla.Scilla;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.profile.StatType;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.scenario.ScenarioService;
import org.hanayori.scilla.manager.leaderboard.Leaderboard;
import org.hanayori.scilla.manager.leaderboard.LeaderboardService;
import org.hanayori.scilla.manager.leaderboard.LeaderboardPlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ScillaPlaceholderAPIExpansion extends PlaceholderExpansion {

    @Inject
    private ScenarioService scenarioService;

    @Inject
    private GameService gameService;

    @Inject
    private LeaderboardService leaderboardService;

    @Override
    public @NotNull String getIdentifier() {
        return "scilla";
    }

    @Override
    public @NotNull String getAuthor() {
        return "Lotiny";
    }

    @Override
    public @NotNull String getVersion() {
        return Scilla.getInstance().getPluginMeta().getVersion();
    }

    @Override
    public @Nullable String onRequest(OfflinePlayer offlinePlayer, @NotNull String params) {
        if (offlinePlayer == null) {
            return "Data not found.";
        }

        String[] args = params.split("_");

        // Check for a placeholder that retrieves the status (enabled/disabled) of a scenario.
        // Example: %scilla_scenario_<name>%
        if (params.contains("scenario")) {
            if (args.length != 2) {
                return null;
            }

            String scenarioName = args[1];
            Scenario scenario = scenarioService.getScenario(scenarioName);
            if (scenario == null) {
                return "Scenario not found.";
            } else {
                return (scenarioService.isEnabled(scenarioName) ? "Enabled" : "Disabled");
            }
        }

        // Check for a placeholder that lists enabled scenarios.
        // Example: %scilla_scenarios%
        if (params.equalsIgnoreCase("scenarios")) {
            return (scenarioService.getEnabledScenarios().isEmpty()
                    ? "None"
                    : scenarioService.getEnabledScenarios().toString());
        }

        // Check for a placeholder that retrieves the host's name.
        // Example: %scilla_host%
        if (params.equalsIgnoreCase("host")) {
            return gameService.getRegistry().getHostName();
        }

        // Check for placeholders related to leaderboards.
        if (params.contains("leaderboard")) {
            if (args.length != 4) {
                return null;
            }

            Leaderboard leaderboard = leaderboardService.getLeaderboardMap().get(StatType.get(args[2]));
            if (leaderboard == null) {
                return "Type not found.";
            }

            try {
                int pos = Integer.parseInt(args[3]);
                LeaderboardPlayer leaderboardPlayer = leaderboard.getPlayers().get(pos);

                // Placeholder for player at a specific position in the leaderboard.
                // Example: %scilla_leaderboard_player_<type>_<position>%
                if (args[1].equalsIgnoreCase("player")) {
                    return leaderboardPlayer.getName();
                }

                // Placeholder for amount at a specific position in the leaderboard.
                // Example: %scilla_leaderboard_amount_<type>_<position>%
                if (args[1].equalsIgnoreCase("amount")) {
                    return String.valueOf(leaderboardPlayer.getPlace());
                }
            } catch (NumberFormatException e) {
                return "Position must be a number.";
            }
        }

        // Return null if no matching placeholder is found.
        return null;
    }
}
