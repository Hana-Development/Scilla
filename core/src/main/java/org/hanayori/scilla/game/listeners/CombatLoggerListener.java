package org.hanayori.scilla.game.listeners;

import org.bukkit.Bukkit;
import org.bukkit.Tag;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityInteractEvent;
import org.bukkit.event.entity.EntityPortalEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.hanayori.scilla.Scilla;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.game.GameState;
import org.hanayori.scilla.game.registry.CombatLogger;
import org.hanayori.scilla.game.registry.GameRegistry;
import org.hanayori.scilla.metadata.MetaStorage;
import org.hanayori.scilla.profile.Profile;
import org.hanayori.scilla.profile.StatType;
import org.hanayori.scilla.profile.Stats;
import org.hanayori.scilla.scenario.ScenarioService;
import org.hanayori.scilla.team.Team;
import org.hanayori.scilla.profile.ProfileService;
import org.hanayori.scilla.utils.KeyEx;
import org.hanayori.scilla.utils.Metadata;
import org.hanayori.scilla.utils.Snapshot;
import org.hanayori.scilla.utils.UHCUtils;
import org.hanayori.scilla.utils.Utilities;
import org.hanayori.scilla.utils.elo.EloUtils;

import java.util.Objects;
import java.util.UUID;

public class CombatLoggerListener implements Listener {

    private GameService gameService() {
        return Scilla.getService(GameService.class);
    }

    private ScenarioService scenarioService() {
        return Scilla.getService(ScenarioService.class);
    }

    private ProfileService profileService() {
        return Scilla.getService(ProfileService.class);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onEntityDeath(EntityDeathEvent event) {
        if (gameService().getRegistry().getCombatLoggers().isEmpty() || !(event.getEntity() instanceof Villager)) {
            return;
        }
        if (Metadata.provideForEntity(event.getEntity()).has(CombatLogger.COMBAT_LOGGER_KEY)) {
            handleCombatLoggerDeath(event);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityInteract(PlayerInteractEntityEvent event) {
        if (gameService().getRegistry().getCombatLoggers().isEmpty() || !(event.getRightClicked() instanceof Villager)) {
            return;
        }
        if (Metadata.provideForEntity(event.getRightClicked()).has(CombatLogger.COMBAT_LOGGER_KEY)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityPortal(EntityPortalEvent event) {
        if (gameService().getRegistry().getCombatLoggers().isEmpty() || !(event.getEntity() instanceof Villager)) {
            return;
        }
        if (Metadata.provideForEntity(event.getEntity()).has(CombatLogger.COMBAT_LOGGER_KEY)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        GameService gameService = gameService();
        if (gameService.getRegistry().getCombatLoggers().isEmpty() || !(event.getEntity() instanceof Villager)) {
            return;
        }
        Player damager = resolvePlayerDamager(event.getDamager());
        if (damager == null) {
            return;
        }
        if (Metadata.provideForEntity(event.getEntity()).has(CombatLogger.COMBAT_LOGGER_KEY)) {
            GameRegistry registry = gameService.getRegistry();
            CombatLogger logger =
                    registry.getCombatLoggers().get(event.getEntity().getUniqueId());

            if (logger != null) {
                Snapshot loggerData =
                        Metadata.provideForPlayer(logger.getPlayerUniqueId()).getOrThrow(KeyEx.SNAPSHOT_KEY);

                if (registry.getState() != GameState.INGAME) {
                    event.setCancelled(true);
                    return;
                }

                if (!registry.isPvpEnabled()) {
                    event.setCancelled(true);
                    return;
                }

                Team damagerTeam = UHCUtils.getTeam(damager);
                Team loggerTeam = loggerData.getTeam();
                if (damagerTeam.isSame(loggerTeam)) {
                    event.setCancelled(true);
                }
            }
        }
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
        if (gameService().getRegistry().getCombatLoggers().isEmpty() || !(event.getEntity() instanceof Villager)) {
            return;
        }
        if (Metadata.provideForEntity(event.getEntity()).has(CombatLogger.COMBAT_LOGGER_KEY)
                && Tag.PRESSURE_PLATES.isTagged(event.getBlock().getType())) {
            event.setCancelled(true);
        }
    }

    private void handleCombatLoggerDeath(EntityDeathEvent event) {
        GameService gameService = gameService();
        GameRegistry registry = gameService.getRegistry();
        UUID entityId = event.getEntity().getUniqueId();

        CombatLogger logger = Objects.requireNonNull(registry.getCombatLoggers().remove(entityId), "CombatLogger not found");
        Metadata.clearEntity(entityId);
        gameService.getCombatLoggerCooldown().removeCooldown(logger);

        UUID playerUuid = logger.getPlayerUniqueId();
        MetaStorage playerMeta = Metadata.provideForPlayer(playerUuid);

        clearLoggerInventory(playerUuid);

        Player killer = Objects.requireNonNull(event.getEntity().getKiller(), "Killer is null");

        ProfileService profileService = profileService();
        Profile killerProfile = profileService.getProfile(killer.getUniqueId());
        Profile dyingProfile = profileService.getProfile(playerUuid);

        updateKillsAndTeams(killer);
        Snapshot snapshot = updateSnapshotLocation(logger, playerMeta);

        updateElo(killerProfile, dyingProfile);
        broadcastCombatLoggerDeath(killerProfile, dyingProfile, playerMeta, killer);

        logger.dropInventory();
        scenarioService().dropScenarioItems(logger.getSpawnedEntity().getLocation());

        finalizeDeath(registry, snapshot, entityId, dyingProfile);
    }

    private void clearLoggerInventory(UUID playerUuid) {
        Player target = Bukkit.getPlayer(playerUuid);
        if (target != null) {
            target.getInventory().clear();
            target.getInventory().setArmorContents(null);
            target.saveData();
        }
    }

    private void updateKillsAndTeams(Player killer) {
        UHCUtils.increaseGameKills(killer);
        if (gameService().getGame().getSetting().getTeamSize() > 1) {
            Team killerTeam = UHCUtils.getTeam(killer);
            if (killerTeam != null) {
                killerTeam.setTeamKills(killerTeam.getTeamKills() + 1);
            }
        }
    }

    private Snapshot updateSnapshotLocation(CombatLogger logger, MetaStorage playerMeta) {
        Snapshot snapshot = playerMeta.getOrThrow(KeyEx.SNAPSHOT_KEY);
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

    private void broadcastCombatLoggerDeath(
            Profile killerProfile, Profile dyingProfile, MetaStorage playerMeta, Player killer) {
        Stats dyingStats = playerMeta.getOrNull(KeyEx.GAME_KILLS_KEY);
        int dyingKills = dyingStats != null ? dyingStats.getAmount() : 0;
        int killerKills = UHCUtils.getGameKills(killer);

        Utilities.broadcast(String.format(
                "<gray>(Combat-Logger) <red>%s <gray>[<red>%d<gray>]<#607B89> was slain by <green>%s <gray>[<green>%d<gray>]",
                dyingProfile.getName(), dyingKills, killerProfile.getName(), killerKills));
    }

    private void finalizeDeath(GameRegistry registry, Snapshot snapshot, UUID entityId, Profile dyingProfile) {
        registry.getPlayers().replace(snapshot.getUuid(), false);
        registry.getCombatLoggers().remove(entityId);
        gameService().checkWinner();
        ProfileService profileService = profileService();
        profileService.save(dyingProfile).thenRun(() -> profileService.evict(dyingProfile.getUniqueId()));
    }
}
