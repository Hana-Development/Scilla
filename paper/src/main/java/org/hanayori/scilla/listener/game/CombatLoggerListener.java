package org.hanayori.scilla.listener.game;

import org.hanayori.aster.schedule.Schedulers;
import org.hanayori.scilla.game.UHCPlayer;
import org.bukkit.Bukkit;
import org.bukkit.Tag;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityInteractEvent;
import org.bukkit.event.entity.EntityPortalEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.hanayori.aster.component.Inject;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.game.GameState;
import org.hanayori.scilla.game.registry.CombatLogger;
import org.hanayori.scilla.game.registry.GameRegistry;
import org.hanayori.scilla.profile.Profile;
import org.hanayori.scilla.profile.StatType;
import org.hanayori.scilla.scenario.ScenarioService;
import org.hanayori.scilla.team.Team;
import org.hanayori.scilla.profile.ProfileService;
import org.hanayori.scilla.game.Snapshot;
import org.hanayori.scilla.utils.DeathMessageFormatter;
import org.hanayori.scilla.utils.UHCUtils;
import org.hanayori.scilla.utils.Utilities;
import org.hanayori.scilla.utils.EloUtils;

import java.util.Objects;
import java.util.UUID;

public class CombatLoggerListener implements Listener {

    @Inject
    private GameService gameService;

    @Inject
    private ScenarioService scenarioService;

    @Inject
    private ProfileService profileService;

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onEntityDeath(EntityDeathEvent event) {
        if (isLogger(event.getEntity())) {
            handleCombatLoggerDeath(event);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityInteract(PlayerInteractEntityEvent event) {
        if (isLogger(event.getRightClicked())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityPortal(EntityPortalEvent event) {
        if (isLogger(event.getEntity())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        GameRegistry registry = gameService.getRegistry();
        CombatLogger logger = registry.getCombatLoggers().get(event.getEntity().getUniqueId());
        Player damager = resolvePlayerDamager(event.getDamager());
        if (logger == null || damager == null) {
            return;
        }

        if (registry.getState() != GameState.INGAME || !registry.isPvpEnabled()) {
            event.setCancelled(true);
            return;
        }

        Team loggerTeam = UHCPlayer.of(logger.getPlayerUniqueId()).getSnapshot().getTeam();
        if (UHCUtils.getTeam(damager).isSame(loggerTeam)) {
            event.setCancelled(true);
        }
    }

    private boolean isLogger(Entity entity) {
        return gameService.getRegistry().getCombatLoggers().containsKey(entity.getUniqueId());
    }

    private static Player resolvePlayerDamager(Entity damager) {
        if (damager instanceof Player player) {
            return player;
        }
        if (damager instanceof Projectile projectile && projectile.getShooter() instanceof Player shooter) {
            return shooter;
        }
        return null;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityPressurePlate(EntityInteractEvent event) {
        if (isLogger(event.getEntity())
                && Tag.PRESSURE_PLATES.isTagged(event.getBlock().getType())) {
            event.setCancelled(true);
        }
    }

    private void handleCombatLoggerDeath(EntityDeathEvent event) {
        GameRegistry registry = gameService.getRegistry();
        UUID entityId = event.getEntity().getUniqueId();

        CombatLogger logger = Objects.requireNonNull(registry.getCombatLoggers().remove(entityId), "CombatLogger not found");
        gameService.getCombatLoggerCooldown().removeCooldown(logger);

        UUID playerUuid = logger.getPlayerUniqueId();
        UHCPlayer playerMeta = UHCPlayer.of(playerUuid);

        clearLoggerInventory(playerUuid);

        Player killer = event.getEntity().getKiller();
        Profile dyingProfile = profileService.getProfile(playerUuid);
        Snapshot snapshot = updateSnapshotLocation(logger, playerMeta);

        if (killer != null) {
            Profile killerProfile = profileService.getProfile(killer.getUniqueId());
            updateKillsAndTeams(killer);
            updateElo(killerProfile, dyingProfile);
            Utilities.broadcast(DeathMessageFormatter.formatCombatLoggerKill(
                    dyingProfile.getName(),
                    playerMeta.getGameKills(),
                    killerProfile.getName(),
                    UHCUtils.getGameKills(killer)));
        } else {
            updateEloNoKiller(dyingProfile);
            Utilities.broadcast(DeathMessageFormatter.formatCombatLoggerDeath(
                    dyingProfile.getName(), playerMeta.getGameKills()));
        }

        logger.dropInventory();
        scenarioService.dropScenarioItems(logger.getSpawnedEntity().getLocation());

        finalizeDeath(registry, snapshot, entityId, dyingProfile);
    }

    private void clearLoggerInventory(UUID playerUuid) {
        Player target = Bukkit.getPlayer(playerUuid);
        if (target != null) {
            Schedulers.getEntityScheduler(target).execute(() -> {
                target.getInventory().clear();
                target.getInventory().setArmorContents(null);
                target.saveData();
            });
        }
    }

    private void updateKillsAndTeams(Player killer) {
        UHCUtils.increaseGameKills(killer);
        if (gameService.getGame().getSetting().getTeamSize() > 1) {
            Team killerTeam = UHCUtils.getTeam(killer);
            if (killerTeam != null) {
                killerTeam.setTeamKills(killerTeam.getTeamKills() + 1);
            }
        }
    }

    private Snapshot updateSnapshotLocation(CombatLogger logger, UHCPlayer playerMeta) {
        Snapshot snapshot = playerMeta.getSnapshot();
        snapshot.setLocation(logger.getSpawnedEntity().getLocation());
        return snapshot;
    }

    private void updateElo(Profile killerProfile, Profile dyingProfile) {
        int killerElo = killerProfile.getStats(StatType.ELO).getAmount();
        int dyingElo = dyingProfile.getStats(StatType.ELO).getAmount();

        // Killer updates
        int newKillerElo = EloUtils.getNewRating(killerElo, dyingElo, true);
        killerProfile.getStats(StatType.KILLS).increase();
        killerProfile.getStats(StatType.ELO).setAmount(newKillerElo);

        // Dying player updates
        int newDyingElo = EloUtils.getNewRating(dyingElo / 2, killerElo, false);
        dyingProfile.getStats(StatType.DEATHS).increase();
        dyingProfile.getStats(StatType.ELO).setAmount(newDyingElo);
    }

    private void updateEloNoKiller(Profile dyingProfile) {
        int dyingElo = dyingProfile.getStats(StatType.ELO).getAmount();
        int newDyingElo = EloUtils.getNewRating(dyingElo / 2, 1000, false);
        dyingProfile.getStats(StatType.DEATHS).increase();
        dyingProfile.getStats(StatType.ELO).setAmount(newDyingElo);
    }

    private void finalizeDeath(GameRegistry registry, Snapshot snapshot, UUID entityId, Profile dyingProfile) {
        registry.getPlayers().replace(snapshot.getUuid(), false);
        registry.getCombatLoggers().remove(entityId);
        gameService.checkWinner();
        profileService.save(dyingProfile).thenRun(() -> profileService.evict(dyingProfile.getUniqueId()));
    }
}
