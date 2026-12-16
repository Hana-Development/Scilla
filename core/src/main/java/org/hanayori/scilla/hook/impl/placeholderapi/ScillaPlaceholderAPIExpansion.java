package org.hanayori.scilla.hook.impl.placeholderapi;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.hanayori.scilla.Scilla;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.game.GameState;
import org.hanayori.scilla.profile.StatType;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.scenario.ScenarioService;
import org.hanayori.scilla.team.Team;
import org.hanayori.scilla.config.impl.MainConfig;
import org.hanayori.scilla.hook.PluginHookService;
import org.hanayori.scilla.manager.leaderboard.Leaderboard;
import org.hanayori.scilla.manager.leaderboard.LeaderboardService;
import org.hanayori.scilla.manager.leaderboard.LeaderboardPlayer;
import org.hanayori.aster.util.text.TextUtil;
import org.hanayori.scilla.utils.UHCUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class ScillaPlaceholderAPIExpansion extends PlaceholderExpansion {

    private final ScenarioService scenarioService;
    private final GameService gameService;
    private final LeaderboardService leaderboardService;
    private final PluginHookService pluginHookService;
    private final MainConfig mainConfig;

    public ScillaPlaceholderAPIExpansion() {
        this.scenarioService = Scilla.getService(ScenarioService.class);
        this.gameService = Scilla.getService(GameService.class);
        this.leaderboardService = Scilla.getService(LeaderboardService.class);
        this.pluginHookService = Scilla.getService(PluginHookService.class);
        this.mainConfig = Scilla.getService(MainConfig.class);
    }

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

        // Check for a placeholder that retrieves the player's nametags.
        // Example: %scilla_nametags%
        if (params.equalsIgnoreCase("nametags")) {
            return this.getNameTag(offlinePlayer.getUniqueId());
        }

        // Check for a placeholder that retrieves the player's health
        // Example: %scilla_health%
        if (params.equalsIgnoreCase("health")) {
            if (scenarioService.isEnabled("Secret Health")) {
                return LegacyComponentSerializer.legacySection().serialize(TextUtil.colorize("<obfuscated>$$"));
            } else {
                Player player = Bukkit.getPlayer(offlinePlayer.getUniqueId());
                if (player == null) {
                    return null;
                }

                return String.valueOf(Math.round(player.getHealth()));
            }
        }

        // Return null if no matching placeholder is found.
        return null;
    }

    private String getNameTag(UUID uuid) {
        MainConfig.NameTag nameTag = mainConfig.getNameTag();
        String color = pluginHookService.getRankHook().getRankColor(uuid);
        if (!UHCUtils.isAlive(uuid)) {
            color = toLegacyColor(nameTag.getSpectator());
        }

        Player player = Bukkit.getPlayer(uuid);
        Team team = UHCUtils.getTeam(player);
        boolean redVsBlue =
                gameService.getRegistry().getState() != GameState.LOBBY && scenarioService.isEnabled("Red vs Blue");
        if (redVsBlue && team != null) {
            color = switch (team.getId()) {
                case 0 -> "&c";
                case 1 -> "&9";
                default -> color;
            };
        }

        if (UHCUtils.hasNoClean(player)) {
            color = toLegacyColor(nameTag.getNoClean());
        }

        if (team != null && scenarioService.isEnabled("Do Not Disturb") && UHCUtils.isInCombat(team)) {
            color = toLegacyColor(nameTag.getDoNotDisturb());
        }

        if (team != null && gameService.getGame().getSetting().getTeamSize() > 1 && !redVsBlue) {
            return color + nameTag.getTeamPrefix().replace("<team>", String.valueOf(team.getId()));
        } else {
            return color;
        }
    }

    private String toLegacyColor(@Nullable NamedTextColor color) {
        if (color == null) {
            return "";
        }
        if (color == NamedTextColor.BLACK) return "&0";
        if (color == NamedTextColor.DARK_BLUE) return "&1";
        if (color == NamedTextColor.DARK_GREEN) return "&2";
        if (color == NamedTextColor.DARK_AQUA) return "&3";
        if (color == NamedTextColor.DARK_RED) return "&4";
        if (color == NamedTextColor.DARK_PURPLE) return "&5";
        if (color == NamedTextColor.GOLD) return "&6";
        if (color == NamedTextColor.GRAY) return "&7";
        if (color == NamedTextColor.DARK_GRAY) return "&8";
        if (color == NamedTextColor.BLUE) return "&9";
        if (color == NamedTextColor.GREEN) return "&a";
        if (color == NamedTextColor.AQUA) return "&b";
        if (color == NamedTextColor.RED) return "&c";
        if (color == NamedTextColor.LIGHT_PURPLE) return "&d";
        if (color == NamedTextColor.YELLOW) return "&e";
        if (color == NamedTextColor.WHITE) return "&f";
        return "";
    }
}
