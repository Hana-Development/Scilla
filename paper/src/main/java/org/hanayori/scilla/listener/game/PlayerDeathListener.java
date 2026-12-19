package org.hanayori.scilla.listener.game;

import org.hanayori.aster.schedule.Schedulers;
import org.hanayori.scilla.Scilla;
import org.hanayori.scilla.game.UHCPlayer;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.ItemStack;
import org.hanayori.aster.component.Inject;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.game.registry.GameRegistry;
import org.hanayori.scilla.profile.Profile;
import org.hanayori.scilla.profile.StatType;
import org.hanayori.scilla.scenario.ScenarioService;
import org.hanayori.scilla.team.Team;
import org.hanayori.scilla.team.TeamService;
import org.hanayori.scilla.config.impl.MainConfig;
import org.hanayori.scilla.profile.ProfileService;
import org.hanayori.scilla.utils.DeathMessageFormatter;
import org.hanayori.scilla.utils.PlayerUtils;
import org.hanayori.aster.util.text.TextUtil;
import org.hanayori.scilla.utils.UHCUtils;
import org.hanayori.scilla.utils.EloUtils;

public class PlayerDeathListener implements Listener {

    @Inject
    private MainConfig mainConfig;

    @Inject
    private GameService gameService;

    @Inject
    private ScenarioService scenarioService;

    @Inject
    private TeamService teamService;

    @Inject
    private ProfileService profileService;

    @EventHandler(priority = EventPriority.HIGHEST)
    public void handlePlayerDeathEvent(PlayerDeathEvent event) {
        GameRegistry registry = gameService.getRegistry();

        Player player = event.getEntity();
        if (!UHCUtils.isAlive(player.getUniqueId())) {
            return;
        }

        Profile profile = profileService.getProfile(player.getUniqueId());
        Player killer = player.getKiller();
        Profile killerProfile = killer == null ? null : profileService.getProfile(killer.getUniqueId());
        Team team = UHCUtils.getTeam(player);

        gameService.registerPlayerDeath(player);
        profile.getStats(StatType.DEATHS).increase();

        if (mainConfig.isStrikeLightningOnDeath()) {
            player.getWorld().strikeLightningEffect(player.getLocation());
        }

        handleDeathMessageAndElo(event, player, profile, killer, killerProfile);

        if (!scenarioService.isEnabled("Safeloot") && !scenarioService.isEnabled("Timebomb")) {
            dropPlayerHead(player);
            scenarioService.dropScenarioItems(player.getLocation());
        }

        cleanupPlayerAndTeam(registry, player, team);

        gameService.checkWinner();
    }

    @EventHandler
    public void handlePlayerRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        GameRegistry registry = gameService.getRegistry();

        World uhcWorld = Bukkit.getWorld(registry.getUhcWorld());
        if (uhcWorld != null) {
            event.setRespawnLocation(UHCUtils.getCenter());

            Runnable makeSpectator = () -> {
                PlayerUtils.clear(player);
                player.setGameMode(GameMode.SPECTATOR);
            };
            // On Canvas the respawning player may not be in any region yet, so wait for their next tick.
            if (Scilla.CANVAS) {
                Schedulers.getEntityScheduler(player).run(makeSpectator);
            } else {
                makeSpectator.run();
            }
        }
    }

    private void handleDeathMessageAndElo(
            PlayerDeathEvent event, Player player, Profile profile, Player killer, Profile killerProfile) {
        UHCPlayer metadata = UHCPlayer.of(player);
        int victimKills = UHCUtils.getGameKills(player);

        if (killerProfile != null) {
            UHCUtils.increaseGameKills(killer);
            killerProfile.getStats(StatType.KILLS).increase();

            String deathMessage = DeathMessageFormatter.formatPlayerDeath(
                    player, victimKills, killer, UHCUtils.getGameKills(killer));
            event.deathMessage(TextUtil.colorize(deathMessage + "<reset>"));

            if (gameService.getGame().getSetting().getTeamSize() > 1) {
                Team killerTeam = UHCUtils.getTeam(killer);
                if (killerTeam != null) {
                    killerTeam.setTeamKills(killerTeam.getTeamKills() + 1);
                }
            }

            updateElo(profile, killerProfile, metadata);
        } else {
            String deathMessage = DeathMessageFormatter.formatPlayerDeath(player, victimKills, null, 0);
            event.deathMessage(TextUtil.colorize(deathMessage + "<reset>"));

            updateEloNoKiller(profile, metadata);
        }
    }

    private void updateElo(Profile dyingProfile, Profile killerProfile, UHCPlayer metadata) {
        int oldPlayerElo = dyingProfile.getStats(StatType.ELO).getAmount();
        int oldKillerElo = killerProfile.getStats(StatType.ELO).getAmount();

        int newPlayerElo = EloUtils.getNewRating(oldPlayerElo, oldKillerElo, false);
        int newKillerElo = EloUtils.getNewRating(oldKillerElo, oldPlayerElo, true);

        metadata.getSnapshot().setElo(oldPlayerElo - newPlayerElo);

        dyingProfile.getStats(StatType.ELO).setAmount(newPlayerElo);
        killerProfile.getStats(StatType.ELO).setAmount(newKillerElo);
    }

    private void updateEloNoKiller(Profile dyingProfile, UHCPlayer metadata) {
        int oldPlayerElo = dyingProfile.getStats(StatType.ELO).getAmount();
        int newPlayerElo = EloUtils.getNewRating(oldPlayerElo, 1000, false);

        metadata.getSnapshot().setElo(oldPlayerElo - newPlayerElo);

        dyingProfile.getStats(StatType.ELO).setAmount(newPlayerElo);
    }

    private void cleanupPlayerAndTeam(GameRegistry registry, Player player, Team team) {
        registry.getPlayers().replace(player.getUniqueId(), false);

        if (team.getMembers(true).isEmpty()) {
            if (scenarioService.isEnabled("Backpacks")) {
                for (ItemStack item :
                        team.getInventory().getContents()) {
                    if (item != null && item.getType() != Material.AIR) {
                        UHCUtils.dropItem(player.getLocation(), item);
                    }
                }
            }
            teamService.getTeams().remove(team.getId());
        }
    }

    private void dropPlayerHead(Player player) {
        ItemStack itemToDrop = ItemBuilder.ofSkull(player.getName()).build();
        UHCUtils.dropItem(player.getLocation(), itemToDrop);
    }
}
