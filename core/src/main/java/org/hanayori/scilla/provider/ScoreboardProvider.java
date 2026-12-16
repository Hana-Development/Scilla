package org.hanayori.scilla.provider;

import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.hanayori.aster.component.Service;
import org.hanayori.aster.scoreboard.ScoreboardAdapter;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.scenario.ScenarioService;
import org.hanayori.scilla.team.Team;
import org.hanayori.scilla.config.impl.ScoreboardConfig;
import org.hanayori.scilla.hook.PluginHookService;
import org.hanayori.scilla.utils.UHCUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ScoreboardProvider extends ScoreboardAdapter {

    private static final String NO_SCENARIOS_LINE = "<white>- <red>None";

    private final GameService gameService;
    private final ScenarioService scenarioService;
    private final PluginHookService pluginHookService;
    private final ScoreboardConfig scoreboardConfig;
    private final PlaceholderProvider placeholderProvider;

    @Override
    public String title(Player player) {
        return scoreboardConfig.getScoreboard().getTitle();
    }

    @Override
    public List<String> lines(Player player) {
        List<String> lines = getScoreboardLines();
        List<String> result = new ArrayList<>(lines.size());

        Team team = UHCUtils.getTeam(player);
        boolean hasStartTask = gameService.getRegistry().getStartTask() != null;
        boolean noCleanActive = scenarioService.isEnabled("No Clean") && UHCUtils.hasNoClean(player);
        boolean dndActive = scenarioService.isEnabled("Do Not Disturb") && team != null && UHCUtils.isInCombat(team);

        for (String line : lines) {
            if (line.equals("<start_timer>") && !hasStartTask) {
                continue;
            }
            if (line.equals("<no_clean>") && !noCleanActive) {
                continue;
            }
            if (line.equals("<dnd>") && !dndActive) {
                continue;
            }
            if (line.equals("<scenarios>")) {
                List<Scenario> enabledScenarios = scenarioService.getEnabledScenarios();
                if (enabledScenarios.isEmpty()) {
                    result.add(NO_SCENARIOS_LINE);
                } else {
                    int maxLines = 2;
                    int more = Math.max(0, enabledScenarios.size() - maxLines);
                    for (int i = 0; i < Math.min(maxLines, enabledScenarios.size()); i++) {
                        result.add("<white>- <#74D2ED>" + enabledScenarios.get(i).getName());
                    }
                    if (more > 0) {
                        result.add("<white>- " + more + " more...");
                    }
                }
                continue;
            }

            result.add(line);
        }

        return result;
    }

    @Override
    public Map<String, String> placeholders(Player player) {
        return placeholderProvider.buildPlaceholders(player);
    }

    private List<String> getScoreboardLines() {
        if (!pluginHookService.getChunkyHook().isCompleted()) {
            return scoreboardConfig.getScoreboard().getLoadChunk();
        }
        return switch (gameService.getRegistry().getState()) {
            case LOBBY -> scoreboardConfig.getScoreboard().getLobby();
            case SCATTERING -> scoreboardConfig.getScoreboard().getScatter();
            case ENDING -> scoreboardConfig.getScoreboard().getEnd();
            case INGAME ->
                gameService.getGame().getSetting().getTeamSize() > 1
                        ? scoreboardConfig.getScoreboard().getGameTeam()
                        : scoreboardConfig.getScoreboard().getGameFFA();
        };
    }
}
