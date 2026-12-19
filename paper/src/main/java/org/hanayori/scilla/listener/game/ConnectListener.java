package org.hanayori.scilla.listener.game;

import org.hanayori.scilla.game.UHCPlayer;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.Location;
import org.hanayori.aster.component.Inject;
import org.hanayori.aster.schedule.Schedulers;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.game.registry.CombatLogger;
import org.hanayori.scilla.team.Team;
import org.hanayori.scilla.team.TeamService;
import org.hanayori.scilla.utils.PlayerUtils;
import org.hanayori.scilla.game.Snapshot;
import org.hanayori.scilla.utils.UHCUtils;

import java.util.Optional;
import java.util.UUID;

public class ConnectListener implements Listener {

    @Inject
    private GameService gameService;

    @Inject
    private TeamService teamService;

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();

        event.joinMessage(null);

        if (UHCUtils.getTeam(player) == null) {
            // The team is only in the map for a moment, which checkWinner must not see.
            synchronized (gameService) {
                Team team = teamService.createTeam(player);
                teamService.getTeams().remove(team.getId());
            }
        }

        Optional<CombatLogger> loggerOpt = gameService.findCombatLogger(uuid);

        if (loggerOpt.isEmpty()) {
            spectate(player);

        } else {
            CombatLogger logger = loggerOpt.get();
            Villager loggerEntity = logger.getSpawnedEntity();

            if (loggerEntity != null) {
                // Removing the logger first decides the race against it being killed or timing out in its own region.
                Schedulers.getEntityScheduler(loggerEntity).execute(() -> {
                    if (!loggerEntity.isValid() || loggerEntity.isDead()) return;

                    Location location = loggerEntity.getLocation();
                    gameService.getRegistry().getCombatLoggers().remove(loggerEntity.getUniqueId());
                    gameService.getCombatLoggerCooldown().removeCooldown(logger);
                    loggerEntity.remove();

                    // Next tick: Canvas cannot teleport a player who is still logging in.
                    Schedulers.getEntityScheduler(player).run(() -> restore(player, location));
                }).whenComplete((ignored, throwable) -> {
                    if (!UHCUtils.isAlive(uuid)) {
                        Schedulers.getEntityScheduler(player).execute(() -> spectate(player));
                    }
                });
            }
        }
    }

    private void spectate(Player player) {
        PlayerUtils.clear(player);
        player.setGameMode(GameMode.SPECTATOR);

        Schedulers.getEntityScheduler(player)
                .runLater(
                        () -> {
                            if (player.isOnline()) {
                                player.teleportAsync(UHCUtils.getCenter());
                            }
                        },
                        5L);
    }

    private void restore(Player player, Location location) {
        UHCPlayer metadata = UHCPlayer.of(player);
        Snapshot snapshot = metadata.getSnapshot();

        player.getActivePotionEffects().forEach(effect -> player.removePotionEffect(effect.getType()));

        UHCUtils.setTeam(player, snapshot.getTeam());
        player.setGameMode(GameMode.SURVIVAL);
        int maxHealth = Math.max((int) snapshot.getMaxHealth(), 20);
        PlayerUtils.setMaxHealth(player, maxHealth);
        player.setHealth(snapshot.getHealth() > 0 ? snapshot.getHealth() : maxHealth);
        player.setLevel(snapshot.getLevel());
        player.setExp(snapshot.getExp());
        player.getInventory().setContents(snapshot.getItems());
        player.getInventory().setArmorContents(snapshot.getArmors());
        snapshot.getEffects().forEach(player::addPotionEffect);

        metadata.setSnapshot(null);
        // Last: on Canvas the player can leave this region as soon as the teleport starts.
        player.teleportAsync(location);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();

        event.quitMessage(null);

        boolean alive = UHCUtils.isAlive(uuid);
        if (alive) {
            CombatLogger logger = new CombatLogger(player);
            logger.setNameFormat("<red>[CombatLogger] " + player.getName());
            logger.spawn(player.getLocation());

            gameService.registerPlayerDeath(player);
            gameService.checkWinner();
        } else {
            UHCPlayer.remove(uuid);
        }
    }
}
