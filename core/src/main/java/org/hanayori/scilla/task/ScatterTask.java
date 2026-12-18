package org.hanayori.scilla.task;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.hanayori.aster.component.Inject;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.game.registry.GameRegistry;
import org.hanayori.scilla.team.Team;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.UHCUtils;
import org.hanayori.scilla.utils.Utilities;

import java.util.UUID;

public class ScatterTask extends AbstractScheduleTask {

    @Inject
    private GameService gameService;

    @Override
    public Runnable tick() {
        return () -> {
            GameRegistry registry = gameService.getRegistry();
            if (registry.getPlayersToScatter().isEmpty()) {
                cancel();
                return;
            }

            UUID uuid = registry.getPlayersToScatter().removeFirst();
            scatter(uuid, registry);
        };
    }

    @Override
    public void onCancel() {
        Utilities.broadcast(Message.SCATTER_FINISHED);

        LastCountdownTask task = new LastCountdownTask();
        gameService.getRegistry().setLastCountdownTask(task);
        task.run(false, 20L);
    }

    private void scatter(UUID uuid, GameRegistry registry) {
        Player player = Bukkit.getPlayer(uuid);
        if (player == null) return;

        Team team = UHCUtils.getTeam(player);
        Location location = team.getScatterLocation();
        if (location == null) {
            World world = Bukkit.getWorld(registry.getUhcWorld());
            if (world == null) return;

            // Lookup failed before the scatter began: retry until the team has a location.
            gameService
                    .findSafeScatterLocation(
                            world, gameService.getGame().getSetting().getBorderSize())
                    .thenAccept(team::setScatterLocation);
            registry.getPlayersToScatter().add(uuid);
            return;
        }

        player.teleportAsync(location).thenAccept(success -> {
            if (success) {
                registry.getPlayersScattered().add(uuid);
            }
        });
    }
}
