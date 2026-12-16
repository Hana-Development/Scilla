package org.hanayori.scilla.game.listeners;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.Scilla;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.game.registry.GameRegistry;
import org.hanayori.scilla.metadata.MetaStorage;
import org.hanayori.scilla.profile.Profile;
import org.hanayori.scilla.profile.StatType;
import org.hanayori.scilla.scenario.ScenarioService;
import org.hanayori.scilla.team.Team;
import org.hanayori.scilla.team.TeamService;
import org.hanayori.scilla.config.impl.MainConfig;
import org.hanayori.scilla.provider.hotbar.HotBar;
import org.hanayori.scilla.profile.ProfileService;
import org.hanayori.scilla.utils.GoldenHead;
import org.hanayori.scilla.utils.KeyEx;
import org.hanayori.scilla.utils.Metadata;
import org.hanayori.scilla.utils.PlayerUtils;
import org.hanayori.scilla.utils.Snapshot;
import org.hanayori.scilla.utils.TeamEx;
import org.hanayori.aster.util.text.TextUtil;
import org.hanayori.scilla.utils.UHCUtils;
import org.hanayori.scilla.utils.elo.EloUtils;

import java.util.List;

public class PlayerDeathListener implements Listener {

    private final boolean playerHeadEnabled;
    private final float playerHeadConsumeTime;
    private final List<PotionEffect> playerHeadConsumeEffects;

    public PlayerDeathListener() {
        MainConfig.Healing.HealingItem healingItem =
                Scilla.getService(MainConfig.class).getHealing().getPlayerHead();
        this.playerHeadEnabled = healingItem.isEnabled();
        this.playerHeadConsumeTime = healingItem.getTime();
        this.playerHeadConsumeEffects = healingItem.getPotionEffects();
    }

    private GameService gameService() {
        return Scilla.getService(GameService.class);
    }

    private ScenarioService scenarioService() {
        return Scilla.getService(ScenarioService.class);
    }

    private TeamService teamService() {
        return Scilla.getService(TeamService.class);
    }

    private ProfileService profileService() {
        return Scilla.getService(ProfileService.class);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void handlePlayerDeathEvent(PlayerDeathEvent event) {
        GameService gameService = gameService();
        ProfileService profileService = profileService();
        ScenarioService scenarioService = scenarioService();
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

        if (Scilla.getService(MainConfig.class).isStrikeLightningOnDeath()) {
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
        GameRegistry registry = gameService().getRegistry();

        World uhcWorld = Bukkit.getWorld(registry.getUhcWorld());
        if (uhcWorld != null) {
            Location respawnLocation = new Location(uhcWorld, 0, uhcWorld.getHighestBlockYAt(0, 0) + 10, 0);

            event.setRespawnLocation(respawnLocation);

            clearPlayer(player);
            player.setGameMode(GameMode.ADVENTURE);

            player.setAllowFlight(true);
            player.setFlying(true);
            HotBar.get().apply(player);
        }
    }

    private void handleDeathMessageAndElo(
            PlayerDeathEvent event, Player player, Profile profile, Player killer, Profile killerProfile) {
        Component deathComponent = event.deathMessage();
        String originalMessage = deathComponent == null
                ? null
                : PlainTextComponentSerializer.plainText().serialize(deathComponent);
        String deathMessage = originalMessage != null ? originalMessage : player.getName() + " died";

        MetaStorage metadata = Metadata.provideForPlayer(player);

        if (killerProfile != null) {
            UHCUtils.increaseGameKills(killer);
            killerProfile.getStats(StatType.KILLS).increase();

            event.deathMessage(TextUtil.colorize(
                    deathMessage
                                    .replace(
                                            player.getName(),
                                            "<red>" + player.getName() + "<gray>[<red>"
                                                    + UHCUtils.getGameKills(player) + "<gray>]<#607B89>")
                                    .replace(
                                            killer.getName(),
                                            "<green>" + killer.getName() + "<gray>[<green>"
                                                    + UHCUtils.getGameKills(killer) + "<gray>]<#607B89>")
                            + "<reset>"));

            if (gameService().getGame().getSetting().getTeamSize() > 1) {
                Team killerTeam = UHCUtils.getTeam(killer);
                if (killerTeam != null) {
                    killerTeam.setTeamKills(killerTeam.getTeamKills() + 1);
                }
            }

            updateElo(profile, killerProfile, metadata);
        } else {
            event.deathMessage(TextUtil.colorize(
                    deathMessage.replace(
                            player.getName(),
                            "<red>" + player.getName() + "<gray>[<red>" + UHCUtils.getGameKills(player)
                                    + "<gray>]<#607B89>")));

            updateEloNoKiller(profile, metadata);
        }
    }

    private void updateElo(Profile dyingProfile, Profile killerProfile, MetaStorage metadata) {
        int oldPlayerElo = dyingProfile.getStats(StatType.ELO).getAmount();
        int oldKillerElo = killerProfile.getStats(StatType.ELO).getAmount();

        int newPlayerElo = EloUtils.getNewRating(oldPlayerElo, oldKillerElo, false);
        int newKillerElo = EloUtils.getNewRating(oldKillerElo, oldPlayerElo, true);

        Snapshot snapshot = metadata.getOrThrow(KeyEx.SNAPSHOT_KEY);
        snapshot.setElo(oldPlayerElo - newPlayerElo);
        metadata.put(KeyEx.SNAPSHOT_KEY, snapshot);

        dyingProfile.getStats(StatType.ELO).setAmount(newPlayerElo);
        killerProfile.getStats(StatType.ELO).setAmount(newKillerElo);
    }

    private void updateEloNoKiller(Profile dyingProfile, MetaStorage metadata) {
        int oldPlayerElo = dyingProfile.getStats(StatType.ELO).getAmount();
        int newPlayerElo = EloUtils.getNewRating(oldPlayerElo, 1000, false);

        Snapshot snapshot = metadata.getOrThrow(KeyEx.SNAPSHOT_KEY);
        snapshot.setElo(oldPlayerElo - newPlayerElo);
        metadata.put(KeyEx.SNAPSHOT_KEY, snapshot);

        dyingProfile.getStats(StatType.ELO).setAmount(newPlayerElo);
    }

    private void cleanupPlayerAndTeam(GameRegistry registry, Player player, Team team) {
        registry.getPlayers().replace(player.getUniqueId(), false);

        if (team.getMembers(true).isEmpty()) {
            if (scenarioService().isEnabled("Backpacks")) {
                for (ItemStack item :
                        team.getStorage().getOrThrow(TeamEx.TEAM_INVENTORY).getContents()) {
                    if (item != null && item.getType() != Material.AIR) {
                        UHCUtils.dropItem(player.getLocation(), item);
                    }
                }
            }
            teamService().getTeams().remove(team.getId());
        }
    }

    private void dropPlayerHead(Player player) {
        ItemStack itemToDrop = ItemBuilder.ofSkull(player.getName()).build();

        if (playerHeadEnabled) {
            GoldenHead.applyConsumable(itemToDrop, playerHeadConsumeTime, playerHeadConsumeEffects);
        }

        UHCUtils.dropItem(player.getLocation(), itemToDrop);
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
