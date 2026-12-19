package org.hanayori.scilla.listener.game;

import lombok.RequiredArgsConstructor;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.hanayori.aster.component.Service;
import org.hanayori.aster.movement.MovementListener;
import org.hanayori.aster.schedule.Schedulers;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.game.GameState;
import org.hanayori.scilla.game.registry.GameRegistry;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.Permission;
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
            // Not back to "from": the player keeps moving until the teleport happens, so that could be outside too.
            Location target = to.clone();
            target.setX(Math.clamp(to.getX(), -100, 100));
            target.setZ(Math.clamp(to.getZ(), -100, 100));
            Schedulers.getEntityScheduler(player).run(() -> player.teleportAsync(target));
            player.sendRichMessage(Message.GAME_SPECTATOR_BOUND_LIMIT);
        }
    }
}
