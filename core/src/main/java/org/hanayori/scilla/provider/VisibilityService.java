package org.hanayori.scilla.provider;

import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.hanayori.aster.component.Service;
import org.hanayori.scilla.Scilla;
import org.hanayori.scilla.game.GameService;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VisibilityService implements Listener {

    private final Scilla plugin;
    private final GameService gameService;

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        update(event.getPlayer());
    }

    public void update(Player player) {
        Map<UUID, Boolean> players = gameService.getRegistry().getPlayers();
        boolean playerAlive = Boolean.TRUE.equals(players.get(player.getUniqueId()));

        for (Player other : Bukkit.getOnlinePlayers()) {
            if (other.equals(player)) {
                continue;
            }
            boolean otherAlive = Boolean.TRUE.equals(players.get(other.getUniqueId()));
            apply(player, playerAlive, other, otherAlive);
            apply(other, otherAlive, player, playerAlive);
        }
    }

    public void updateAll() {
        Collection<? extends Player> online = Bukkit.getOnlinePlayers();
        if (online.size() <= 1) {
            return;
        }
        Map<UUID, Boolean> players = gameService.getRegistry().getPlayers();

        for (Player viewer : online) {
            boolean viewerAlive = Boolean.TRUE.equals(players.get(viewer.getUniqueId()));
            for (Player target : online) {
                if (viewer.equals(target)) {
                    continue;
                }
                boolean targetAlive = Boolean.TRUE.equals(players.get(target.getUniqueId()));
                apply(viewer, viewerAlive, target, targetAlive);
            }
        }
    }

    private void apply(Player viewer, boolean viewerAlive, Player target, boolean targetAlive) {
        boolean shouldShow = targetAlive || !viewerAlive;
        if (shouldShow) {
            if (!viewer.canSee(target)) {
                viewer.showPlayer(plugin, target);
            }
        } else if (viewer.canSee(target)) {
            viewer.hidePlayer(plugin, target);
        }
    }
}
