package org.hanayori.scilla.listener.game;

import lombok.RequiredArgsConstructor;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.hanayori.aster.component.Service;
import org.hanayori.aster.movement.MovementListener;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.game.GameState;
import org.hanayori.scilla.game.registry.GameRegistry;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.Permission;
import org.hanayori.scilla.utils.PlayerUtils;
import org.hanayori.scilla.utils.UHCUtils;
import org.jetbrains.annotations.NotNull;

@Service
@RequiredArgsConstructor
public class PlayerMoveListener implements MovementListener {

    private final GameService gameService;

    @Override
    public void onMove(@NotNull Player player, @NotNull Location from, @NotNull Location to) {
        if (from.getBlockX() == to.getBlockX() && from.getBlockZ() == to.getBlockZ()) {
            return;
        }

        GameRegistry registry = gameService.getRegistry();
        if (registry.getState() != GameState.INGAME) {
            return;
        }

        if (Math.abs(to.getBlockX()) <= 100 && Math.abs(to.getBlockZ()) <= 100) {
            return;
        }

        if (!UHCUtils.isAlive(player.getUniqueId()) && !player.hasPermission(Permission.SPECTATE_BYPASS)) {
            player.setSpectatorTarget(null);
            PlayerUtils.teleport(player, from);
            player.sendRichMessage(Message.GAME_SPECTATOR_BOUND_LIMIT);
        }
    }
}
