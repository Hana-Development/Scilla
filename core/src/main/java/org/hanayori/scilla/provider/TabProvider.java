package org.hanayori.scilla.provider;

import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.hanayori.aster.component.Service;
import org.hanayori.aster.tab.TabAdapter;
import org.hanayori.scilla.game.Game;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.game.GameState;
import org.hanayori.scilla.team.Team;
import org.hanayori.scilla.utils.UHCUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TabProvider extends TabAdapter {

    private final GameService gameService;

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
