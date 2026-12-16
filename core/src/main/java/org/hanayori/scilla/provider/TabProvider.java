package org.hanayori.scilla.provider;

import io.papermc.paper.scoreboard.numbers.NumberFormat;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.RenderType;
import org.bukkit.scoreboard.Score;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.ScoreboardManager;
import org.hanayori.aster.component.PostInit;
import org.hanayori.aster.component.PreDestroy;
import org.hanayori.aster.component.Service;
import org.hanayori.aster.tab.TabAdapter;
import org.hanayori.scilla.game.Game;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.game.GameState;
import org.hanayori.scilla.scenario.ScenarioService;
import org.hanayori.scilla.team.Team;
import org.hanayori.scilla.utils.UHCUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TabProvider extends TabAdapter {

    private static final String TAB_HEALTH_OBJECTIVE = "scilla_tab_hp";

    private final GameService gameService;
    private final ScenarioService scenarioService;

    @PostInit
    @PreDestroy
    public void clearTabHealth() {
        ScoreboardManager manager = Bukkit.getScoreboardManager();
        if (manager == null) {
            return;
        }
        Objective objective = manager.getMainScoreboard().getObjective(TAB_HEALTH_OBJECTIVE);
        if (objective != null) {
            objective.unregister();
        }
    }

    public void updateTabHealth() {
        ScoreboardManager manager = Bukkit.getScoreboardManager();
        if (manager == null) {
            return;
        }

        Scoreboard scoreboard = manager.getMainScoreboard();
        boolean showHealth = gameService.getRegistry() != null
                && gameService.getRegistry().getState() == GameState.INGAME
                && !scenarioService.isEnabled("Secret Health");

        if (!showHealth) {
            Objective objective = scoreboard.getObjective(TAB_HEALTH_OBJECTIVE);
            if (objective != null) {
                objective.unregister();
            }
            return;
        }

        Objective objective = scoreboard.getObjective(TAB_HEALTH_OBJECTIVE);
        if (objective == null) {
            objective = scoreboard.registerNewObjective(
                    TAB_HEALTH_OBJECTIVE,
                    Criteria.DUMMY,
                    Component.empty(),
                    RenderType.INTEGER);
            objective.numberFormat(NumberFormat.styled(NamedTextColor.YELLOW));
        }
        if (objective.getDisplaySlot() != DisplaySlot.PLAYER_LIST) {
            objective.setDisplaySlot(DisplaySlot.PLAYER_LIST);
        }

        for (Player player : Bukkit.getOnlinePlayers()) {
            Score score = objective.getScore(player.getName());
            if (!UHCUtils.isAlive(player.getUniqueId())) {
                if (score.isScoreSet()) {
                    score.resetScore();
                }
                continue;
            }

            int health = (int) Math.ceil(player.getHealth() + player.getAbsorptionAmount());
            if (!score.isScoreSet() || score.getScore() != health) {
                score.setScore(health);
            }
        }
    }

    @Override
    public List<String> header(Player player) {
        return List.of();
    }

    @Override
    public List<String> footer(Player player) {
        return List.of();
    }

    @Override
    public String listName(Player player) {
        if (!UHCUtils.isAlive(player.getUniqueId())) {
            return "<gray>[Spec] <player>";
        }

        if (isTeamGame()) {
            Team team = UHCUtils.getTeam(player);
            if (team != null) {
                return "<" + team.getColor() + "><player>";
            }
        }

        if (gameService.getRegistry() != null
                && gameService.getRegistry().getState() == GameState.INGAME) {
            return "<player>";
        }

        return null;
    }

    @Override
    public int listOrder(Player player) {
        if (!UHCUtils.isAlive(player.getUniqueId())) {
            return 0;
        }

        if (!isTeamGame()) {
            return 1;
        }

        Team team = UHCUtils.getTeam(player);
        if (team == null) {
            return 1;
        }

        // Higher values sort first in TabAdapter#listOrder (Team 0 first, then 1, 2, 3..., spectators last at 0).
        return Math.max(2, 100_000 - team.getId());
    }

    private boolean isTeamGame() {
        Game game = gameService.getGame();
        return game != null && game.getSetting().getTeamSize() > 1;
    }
}
