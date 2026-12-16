package org.hanayori.scilla.task;

import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.hanayori.aster.schedule.Schedulers;
import org.hanayori.scilla.Scilla;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.game.GameState;
import org.hanayori.scilla.game.registry.GameRegistry;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.scenario.ScenarioService;
import org.hanayori.scilla.team.Team;
import org.hanayori.scilla.team.TeamService;
import org.hanayori.scilla.config.impl.MainConfig;
import org.hanayori.scilla.manager.PracticeService;
import org.hanayori.scilla.manager.WorldService;
import org.hanayori.scilla.manager.border.BorderService;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.PlayerUtils;
import org.hanayori.scilla.utils.TeamEx;
import org.hanayori.scilla.utils.TimeFormatUtils;
import org.hanayori.scilla.utils.UHCUtils;
import org.hanayori.scilla.utils.Utilities;

import java.util.UUID;

@Getter
public class StartTask extends AbstractScheduleTask {

    private final boolean force;
    private final String clearChatString;

    public StartTask(int seconds, boolean force) {
        setSeconds(seconds + 1);
        this.force = force;
        this.clearChatString = " \n".repeat(100);
    }

    private GameService gameService() {
        return Scilla.getService(GameService.class);
    }

    private PracticeService practiceService() {
        return Scilla.getService(PracticeService.class);
    }

    private WorldService worldService() {
        return Scilla.getService(WorldService.class);
    }

    private BorderService borderService() {
        return Scilla.getService(BorderService.class);
    }

    private ScenarioService scenarioService() {
        return Scilla.getService(ScenarioService.class);
    }

    private TeamService teamService() {
        return Scilla.getService(TeamService.class);
    }

    @Override
    public Runnable tick() {
        return () -> {
            decrementSeconds();
            int currentSeconds = getSeconds();

            MainConfig config = Scilla.getService(MainConfig.class);
            MainConfig.AutoStart autoStart = config.getAutoStart();
            GameService gameService = gameService();

            if (autoStart.isEnabled() && !force) {
                if (autoStart.getMinPlayers()
                        > gameService.getRegistry().getPlayers().size()) {
                    if (autoStart.isCanceled()) {
                        cancelCountdown(autoStart);
                        return;
                    }
                }
            }

            if (currentSeconds <= 0) {
                cancel();
                return;
            }

            if (isImportanceSeconds(currentSeconds)) {
                if (currentSeconds == (config.getWhitelistOffBefore() * 60)) {
                    if (gameService.getRegistry().isWhitelist()) {
                        gameService.getRegistry().setWhitelist(Bukkit.getConsoleSender(), false);
                    }
                }

                PracticeService practiceService = practiceService();
                if (currentSeconds == 60 && practiceService.isOpened()) {
                    practiceService.setOpened(false, Bukkit.getConsoleSender());
                }

                Utilities.broadcast(
                        Message.SCATTER_TIME.replace("<time>", TimeFormatUtils.formatTimeUnit(currentSeconds)));
            }
        };
    }

    @Override
    public void onCancel() {
        handleScatter();
    }

    private void cancelCountdown(MainConfig.AutoStart autoStart) {
        remove();
        gameService().getRegistry().setStartTask(null);
        PlayerUtils.playSound(Sound.UI_BUTTON_CLICK);
        Utilities.broadcast("<red>The countdown time has been cancelled.");

        if (autoStart.getAnnounce().isEnabled()) {
            new AnnounceTask().run(true, 20L);
        }
    }

    private void handleScatter() {
        GameService gameService = gameService();
        WorldService worldService = worldService();
        BorderService borderService = borderService();
        ScenarioService scenarioService = scenarioService();

        GameRegistry registry = gameService.getRegistry();
        registry.setState(GameState.SCATTERING);
        World world = Bukkit.getWorld(registry.getUhcWorld());

        if (world == null) return;

        worldService.clearEntities(world);

        scenarioService.getScenariosToEnable().forEach(name -> {
            Scenario scenario = scenarioService.getScenario(name);
            scenarioService.enable(scenario, gameService, Bukkit.getConsoleSender(), false);
        });

        if (!gameService.getGame().getSetting().isChatBeforePvp()) {
            registry.setChatMuted(true);
        }

        int borderSize = gameService.getGame().getSetting().getBorderSize();
        int height = borderService.getBorderHeight();
        borderService.shrinkBorder(world.getName(), borderSize, height);

        Schedulers.getGlobalScheduler()
                .runLater(
                        () -> {
                            Utilities.setGameRule(world, "advance_time", false);
                            worldService.unloadUnusedWorld();

                            processPlayersForScattering(world, borderSize);
                            new ScatterTask().run(false, 15L);
                        },
                        20L);
    }

    private void processPlayersForScattering(World world, int borderSize) {
        for (UUID uuid : gameService().getRegistry().getAlivePlayers()) {
            Player player = Bukkit.getPlayer(uuid);
            if (player != null) {
                handlePlayerScattering(player, world, borderSize);
            }
        }
    }

    private void handlePlayerScattering(Player player, World world, int borderSize) {
        GameService gameService = gameService();
        if (gameService.getRegistry().isClearChat()) {
            player.sendRichMessage(this.clearChatString);
        }

        clearPlayer(player);

        Team team = UHCUtils.getTeam(player);

        if (team == null) {
            team = assignTeam(player);
        }

        setScatterLocationIfNeeded(team, world, borderSize);

        gameService.getRegistry().getPlayersToScatter().add(player.getUniqueId());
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

    private Team assignTeam(Player player) {
        if (scenarioService().isEnabled("Red vs Blue")) {
            return handleRedVsBlueTeam(player);
        } else {
            return handleNormalTeam(player);
        }
    }

    private Team handleRedVsBlueTeam(Player player) {
        TeamService teamService = teamService();
        Team redTeam = teamService.getTeams().get(0);
        Team blueTeam = teamService.getTeams().get(1);

        if (redTeam == null) {
            teamService.createTeam(0, player);
            return teamService.getTeams().get(0);
        }

        if (blueTeam == null) {
            teamService.createTeam(1, player);
            return teamService.getTeams().get(1);
        }

        Team smallerTeam =
                redTeam.getMembers(true).size() > blueTeam.getMembers(true).size() ? blueTeam : redTeam;

        smallerTeam.addMember(player);
        return smallerTeam;
    }

    private Team handleNormalTeam(Player player) {
        GameService gameService = gameService();
        TeamService teamService = teamService();
        if (gameService.getGame().getSetting().getTeamSize() == 1 || scenarioService().isEnabled("Love At First Sight")) {
            teamService.createTeam(player);
            return UHCUtils.getTeam(player);
        }

        for (Team allTeam : teamService.getTeams().values()) {
            boolean isFill = allTeam.getStorage().getOrThrow(TeamEx.TEAM_FILL);
            if (isFill
                    && allTeam.getMembers(true).size()
                            < gameService.getGame().getSetting().getTeamSize()) {
                allTeam.addMember(player);
                return allTeam;
            }
        }

        teamService.createTeam(player);
        return UHCUtils.getTeam(player);
    }

    private void setScatterLocationIfNeeded(Team team, World world, int borderSize) {
        if (team == null) return;

        if (!team.getStorage().has(TeamEx.SCATTER_LOCATION)) {
            Location safeLoc = gameService().findSafeScatterLocation(world, borderSize);
            team.getStorage().put(TeamEx.SCATTER_LOCATION, safeLoc);
        }
    }
}
