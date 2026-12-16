package org.hanayori.scilla.game.listeners;

import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.hanayori.aster.schedule.Schedulers;
import org.hanayori.scilla.Scilla;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.game.registry.CombatLogger;
import org.hanayori.scilla.metadata.MetaStorage;
import org.hanayori.scilla.team.Team;
import org.hanayori.scilla.team.TeamService;
import org.hanayori.scilla.provider.hotbar.HotBar;
import org.hanayori.scilla.utils.KeyEx;
import org.hanayori.scilla.utils.Metadata;
import org.hanayori.scilla.utils.PlayerUtils;
import org.hanayori.scilla.utils.Snapshot;
import org.hanayori.scilla.utils.UHCUtils;

import java.util.Optional;
import java.util.UUID;

public class ConnectListener implements Listener {

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();
        GameService gameService = Scilla.getService(GameService.class);
        TeamService teamService = Scilla.getService(TeamService.class);

        event.joinMessage(null);

        if (UHCUtils.getTeam(player) == null) {
            Team team = teamService.createTeam(player);
            teamService.getTeams().remove(team.getId());
        }

        Optional<CombatLogger> loggerOpt = gameService.findCombatLogger(player);

        if (loggerOpt.isEmpty()) {
            clearPlayer(player);

            Schedulers.getGlobalScheduler()
                    .runLater(
                            () -> {
                                player.setAllowFlight(true);
                                player.setFlying(true);
                                player.setGameMode(GameMode.ADVENTURE);
                                player.teleport(UHCUtils.getCenter());
                                HotBar.get().apply(player);
                            },
                            5L);

        } else {
            CombatLogger logger = loggerOpt.get();
            Villager loggerEntity = logger.getSpawnedEntity();

            if (loggerEntity != null && loggerEntity.isValid() && !loggerEntity.isDead()) {
                MetaStorage metadata = Metadata.provideForPlayer(player);
                Snapshot snapshot = metadata.getOrThrow(KeyEx.SNAPSHOT_KEY);

                player.getActivePotionEffects().forEach(effect -> player.removePotionEffect(effect.getType()));

                Team team = snapshot.getTeam();
                UHCUtils.setTeam(player, team);
                player.setGameMode(GameMode.SURVIVAL);
                player.teleport(loggerEntity.getLocation());
                int maxHealth = Math.max((int) snapshot.getMaxHealth(), 20);
                PlayerUtils.setMaxHealth(player, maxHealth);
                player.setHealth(snapshot.getHealth() > 0 ? snapshot.getHealth() : maxHealth);
                player.setLevel(snapshot.getLevel());
                player.setExp(snapshot.getExp());
                player.getInventory().setContents(snapshot.getItems());
                player.getInventory().setArmorContents(snapshot.getArmors());
                snapshot.getEffects().forEach(player::addPotionEffect);

                metadata.remove(KeyEx.SNAPSHOT_KEY);

                gameService.getRegistry().getCombatLoggers().remove(loggerEntity.getUniqueId());
                gameService.getCombatLoggerCooldown().removeCooldown(logger);
                loggerEntity.remove();
            }
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();
        GameService gameService = Scilla.getService(GameService.class);

        event.quitMessage(null);

        boolean alive = UHCUtils.isAlive(uuid);
        if (alive) {
            CombatLogger logger = new CombatLogger(player);
            logger.setNameFormat("<red>[CombatLogger] " + player.getName());
            logger.spawn(player.getLocation());

            gameService.registerPlayerDeath(player);
            gameService.checkWinner();
        } else {
            Metadata.clearPlayer(uuid);
        }
    }

    private void clearPlayer(Player player) {
        player.setHealth(PlayerUtils.getMaxHealth(player));
        player.setFoodLevel(20);
        player.setSaturation(12.8f);
        player.setMaximumNoDamageTicks(20);
        player.setFireTicks(0);
        player.setFallDistance(0.0f);
        player.setLevel(0);
        player.setExp(0.0f);
        player.setWalkSpeed(0.2f);
        player.setFlySpeed(0.1f);
        player.getInventory().setHeldItemSlot(0);
        player.setAllowFlight(false);
        player.getInventory().clear();
        player.getInventory().setArmorContents(null);
        player.closeInventory();
        player.getActivePotionEffects().forEach(effect -> player.removePotionEffect(effect.getType()));
    }
}
