package org.hanayori.scilla.task;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.hanayori.scilla.Scilla;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.game.registry.GameRegistry;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.TeamEx;
import org.hanayori.scilla.utils.UHCUtils;
import org.hanayori.scilla.utils.Utilities;

import java.util.UUID;

public class ScatterTask extends AbstractScheduleTask {

    @Override
    public Runnable tick() {
        return () -> {
            GameService gameService = Scilla.getService(GameService.class);
            GameRegistry registry = gameService.getRegistry();
            if (registry.getPlayersToScatter().isEmpty()) {
                cancel();
                return;
            }

            UUID uuid = registry.getPlayersToScatter().removeFirst();
            scatter(uuid, gameService, registry);
        };
    }

    @Override
    public void onCancel() {
        Utilities.broadcast(Message.SCATTER_FINISHED);

        LastCountdownTask task = new LastCountdownTask();
        Scilla.getService(GameService.class).getRegistry().setLastCountdownTask(task);
        task.run(false, 20L);
    }

    private void scatter(UUID uuid, GameService gameService, GameRegistry registry) {
        Player player = Bukkit.getPlayer(uuid);
        if (player == null) return;

        Location location = UHCUtils.getTeam(player).getStorage().getOrNull(TeamEx.SCATTER_LOCATION);
        if (location == null) {
            World world = Bukkit.getWorld(registry.getUhcWorld());
            if (world == null) return;

            location = gameService.findSafeScatterLocation(
                    world, gameService.getGame().getSetting().getBorderSize());
        }

        player.teleport(location);
        registry.getPlayersScattered().add(uuid);
    }
}
