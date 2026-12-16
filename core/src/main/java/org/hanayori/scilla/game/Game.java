package org.hanayori.scilla.game;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.bukkit.event.HandlerList;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.hanayori.aster.component.Inject;
import org.hanayori.aster.schedule.Schedulers;
import org.hanayori.scilla.api.event.ScillaPlayerScatterEvent;
import org.hanayori.scilla.api.event.ScillaGameStartEvent;
import org.hanayori.scilla.api.event.ScillaGameWinEvent;
import org.hanayori.scilla.game.registry.GameRegistry;
import org.hanayori.scilla.profile.Profile;
import org.hanayori.scilla.profile.StatType;
import org.hanayori.scilla.scenario.ScenarioService;
import org.hanayori.scilla.team.Team;
import org.hanayori.scilla.team.TeamService;
import org.hanayori.scilla.config.impl.MainConfig;
import org.hanayori.scilla.game.listeners.CombatListener;
import org.hanayori.scilla.game.listeners.CombatLoggerListener;
import org.hanayori.scilla.game.listeners.ConnectListener;
import org.hanayori.scilla.game.listeners.GameListener;
import org.hanayori.scilla.game.listeners.PlayerDeathListener;
import org.hanayori.scilla.manager.WorldService;
import org.hanayori.scilla.manager.border.BorderService;
import org.hanayori.scilla.manager.border.visual.VisualBorderGenerator;
import org.hanayori.scilla.profile.ProfileService;
import org.hanayori.scilla.task.BorderTask;
import org.hanayori.scilla.task.GameTask;
import org.hanayori.scilla.task.RebootTask;
import org.hanayori.scilla.utils.PlayerUtils;
import org.hanayori.scilla.utils.UHCUtils;
import org.hanayori.scilla.utils.Utilities;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@RequiredArgsConstructor
public class Game {

    @Getter
    private final GameSetting setting;

    @Inject
    private GameService gameService;

    @Inject
    private WorldService worldService;

    @Inject
    private ScenarioService scenarioService;

    @Inject
    private BorderService borderService;

    @Inject
    private ProfileService profileService;

    @Inject
    private TeamService teamService;

    @Inject
    private MainConfig mainConfig;

    @Inject
    private VisualBorderGenerator visualBorderGenerator;

    private final List<Listener> listeners = List.of(
            new CombatListener(),
            new CombatLoggerListener(),
            new ConnectListener(),
            new GameListener(),
            new PlayerDeathListener());

    public List<Listener> listener() {
        return this.listeners;
    }

    public void start() {
        registerListeners();

        GameRegistry registry = gameService.getRegistry();
        int borderSize = gameService.getGame().getSetting().getBorderSize();
        borderService.setWorldBorder(registry.getUhcWorld(), borderSize);
        if (gameService.getGame().getSetting().isNether()) {
            borderService.setWorldBorder(registry.getNetherWorld(), borderSize / worldService.getNetherScale());
        }

        PlayerUtils.playSound(Sound.ENTITY_EXPERIENCE_ORB_PICKUP);

        registry.getAlivePlayers().stream()
                .map(Bukkit::getPlayer)
                .filter(Objects::nonNull)
                .forEach(player -> {
                    UUID uuid = player.getUniqueId();
                    UHCUtils.giveStarterItem(player);
                    Schedulers.getGlobalScheduler()
                            .run(() -> Bukkit.getPluginManager().callEvent(new ScillaPlayerScatterEvent(player, false)));

                    profileService
                            .getProfile(uuid)
                            .getStats(StatType.GAME_PLAYED)
                            .increase();
                });

        Schedulers.getGlobalScheduler().run(() -> {
            World gameWorld = Bukkit.getWorld(registry.getUhcWorld());
            if (gameWorld != null) {
                worldService.clearEntities(gameWorld);
                Utilities.setGameRule(gameWorld, "advance_time", true);
                gameWorld.setTime(0);
            }
        });

        if (!scenarioService.isEnabled("Custom Craft")
                && mainConfig.getHealing().getGoldenHead().isEnabled()) {
            gameService.addGoldenHeadRecipe();
        }

        GameTask gameTask = new GameTask();
        registry.setGameTask(gameTask);
        gameTask.run(true, 20L);

        BorderTask borderTask = new BorderTask();
        registry.setBorderTask(borderTask);
        borderTask.run(true, 20L);

        registry.setState(GameState.INGAME);

        visualBorderGenerator.enable();

        Bukkit.getServer().getPluginManager().callEvent(new ScillaGameStartEvent());
    }

    public void stop() {
        unregisterListeners();

        GameRegistry registry = gameService.getRegistry();
        Team winningTeam = teamService.getTeams().values().stream().findFirst().orElseThrow();
        List<UUID> winners = winningTeam.getMembers(false);
        registry.setState(GameState.ENDING);

        List<String> winnerNames = new ArrayList<>(winners.size());
        winners.forEach(uuid -> {
            Profile profile = profileService.getProfile(uuid);
            if (profile != null) {
                profile.getStats(StatType.WINS).increase();
                if (profile.getName() != null) {
                    winnerNames.add(profile.getName());
                }
            }

            Player player = Bukkit.getPlayer(uuid);
            if (player != null) {
                player.getWorld().strikeLightningEffect(player.getLocation());
            } else if (profile != null) {
                profileService.save(profile);
            }
        });

        String message = "<green>Congratulations to <#74D2ED>"
                + String.join(", ", winnerNames)
                + "<green> for winning this UHC game!";
        Utilities.broadcast(message);

        RebootTask rebootTask = new RebootTask();
        registry.setRebootTask(rebootTask);
        rebootTask.run(true, 20L);

        Bukkit.getPluginManager().callEvent(new ScillaGameWinEvent(winners));
    }

    public void registerListeners() {
        Plugin plugin = Objects.requireNonNull(Bukkit.getPluginManager().getPlugin("Scilla"), "Scilla plugin not loaded");
        listener().forEach(listener -> Bukkit.getPluginManager().registerEvents(listener, plugin));
    }

    public void unregisterListeners() {
        listener().forEach(HandlerList::unregisterAll);
    }
}
