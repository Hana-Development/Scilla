package org.hanayori.scilla.listener;

import lombok.RequiredArgsConstructor;
import org.bukkit.World;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.LeavesDecayEvent;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.weather.ThunderChangeEvent;
import org.bukkit.event.weather.WeatherChangeEvent;
import org.hanayori.aster.component.Service;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.game.GameState;
import org.hanayori.scilla.game.registry.GameRegistry;

@Service
@RequiredArgsConstructor
public class WorldListener implements Listener {

    private final GameService gameService;

    private boolean isGameStarted() {
        GameState state = gameService.getRegistry().getState();
        return state == GameState.INGAME || state == GameState.ENDING;
    }

    @EventHandler
    public void onCreatureSpawn(CreatureSpawnEvent event) {
        if (isGameStarted()) return;

        if (isLobbyWorld(event.getEntity().getWorld())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onLeavesDecay(LeavesDecayEvent event) {
        if (isGameStarted()) return;

        if (isLobbyWorld(event.getBlock().getWorld())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onWeatherChange(WeatherChangeEvent event) {
        if (event.toWeatherState()) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onThunderChange(ThunderChangeEvent event) {
        if (event.toThunderState()) {
            event.setCancelled(true);
        }
    }

    private boolean isLobbyWorld(World world) {
        GameRegistry registry = gameService.getRegistry();
        return !registry.getUhcWorld().equals(world.getName())
                && !registry.getNetherWorld().equals(world.getName());
    }
}
