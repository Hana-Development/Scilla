package org.hanayori.scilla.game;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.hanayori.aster.component.DependsOn;
import org.hanayori.aster.component.Inject;
import org.hanayori.aster.component.PostInit;
import org.hanayori.aster.component.Service;
import org.hanayori.aster.nametag.NameTagService;
import org.hanayori.aster.schedule.Schedulers;
import org.hanayori.scilla.api.event.ScillaFinalHealEvent;
import org.hanayori.scilla.api.event.ScillaGracePeriodEndEvent;
import org.hanayori.scilla.game.registry.CombatLogger;
import org.hanayori.scilla.game.registry.GameRegistry;
import org.hanayori.scilla.profile.Profile;
import org.hanayori.scilla.profile.StatType;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.scenario.ScenarioService;
import org.hanayori.scilla.team.Team;
import org.hanayori.scilla.team.TeamService;
import org.hanayori.scilla.config.ConfigService;
import org.hanayori.scilla.config.impl.MainConfig;
import org.hanayori.scilla.config.impl.UHCConfig;
import org.hanayori.scilla.hook.PluginHookService;
import org.hanayori.scilla.hook.impl.apollo.ApolloHook;
import org.hanayori.scilla.ui.TabProvider;
import org.hanayori.scilla.profile.ProfileService;
import org.hanayori.scilla.task.AnnounceTask;
import org.hanayori.scilla.utils.GoldenHead;
import org.hanayori.scilla.utils.DeathMessageFormatter;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.PlayerUtils;
import org.hanayori.scilla.utils.UHCUtils;
import org.hanayori.scilla.utils.Utilities;
import org.hanayori.scilla.utils.cooldown.CombatLoggerCooldown;

import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

@DependsOn(ConfigService.class)
@Service
@Slf4j
public class GameService {

    public static final NamespacedKey GOLDEN_HEAD_KEY = new NamespacedKey("scilla", "golden-head");

    @Inject
    private TeamService teamService;

    @Inject
    private PluginHookService pluginHookService;

    @Inject
    private ScenarioService scenarioService;

    @Inject
    private ProfileService profileService;

    @Inject
    private NameTagService nameTagService;

    @Inject
    private TabProvider tabProvider;

    @Inject
    private MainConfig mainConfig;

    @Inject
    private UHCConfig uhcConfig;

    @Getter
    private final Map<UUID, GameSetting> gameSettingMap = new ConcurrentHashMap<>();

    @Getter
    private GameRegistry registry;

    @Getter
    private Game game;

    private UUID settingToLoad;

    @Getter
    private CombatLoggerCooldown combatLoggerCooldown;

    @PostInit
    public void onPostInit() {
        this.registry = new GameRegistry(mainConfig);
        this.combatLoggerCooldown =
                new CombatLoggerCooldown((mainConfig.getLogoutTimer() * 60L) * 1000L, CombatLogger::remove);
        setupScoreboardTask();
        addGoldenHeadRecipe();

        scenarioService.registerScenarios();
        loadSettings();
        loadGame(settingToLoad);

        if (mainConfig.getAutoStart().isEnabled()
                && mainConfig.getAutoStart().getAnnounce().isEnabled()) {
            new AnnounceTask().run(true, 20L);
        }
    }

    private void setupScoreboardTask() {
        Schedulers.getGlobalScheduler()
                .runTimer(
                        () -> {
                            if (Bukkit.getOnlinePlayers().isEmpty()) {
                                return;
                            }

                            nameTagService.updateAll();
                            tabProvider.updateTabHealth();

                            ApolloHook apolloHook = pluginHookService.getApolloHook();
                            if (apolloHook != null) {
                                teamService.getTeams().values().forEach(apolloHook::refreshTeam);
                            }
                        },
                        20L,
                        20L);
    }

    private void loadSettings() {
        for (Map.Entry<UUID, UHCConfig.GameConfig> entry :
                uhcConfig.getGameConfig().entrySet()) {
            UUID id = entry.getKey();
            UHCConfig.GameConfig gameConfig = entry.getValue();

            GameSetting loadedSetting = new GameSetting(id);
            loadedSetting.setConfigName(gameConfig.getName());
            loadedSetting.setSavedBy(gameConfig.getSavedBy());
            loadedSetting.setSavedDate(gameConfig.getSavedDate().toString());
            loadedSetting.setTeamSize(gameConfig.getSetting().getTeamSize());
            loadedSetting.setFinalHeal(gameConfig.getSetting().getFinalHeal());
            loadedSetting.setGracePeriod(gameConfig.getSetting().getGracePeriod());
            loadedSetting.setBorderSize(gameConfig.getSetting().getBorderSize());
            loadedSetting.setFirstShrink(gameConfig.getSetting().getFirstShrink());
            loadedSetting.setNetherTime(gameConfig.getSetting().getNetherTime());
            loadedSetting.setAppleRate(gameConfig.getSetting().getAppleRate());
            loadedSetting.setLastBorderFlat(gameConfig.getSetting().isLastBorderFlat());
            loadedSetting.setLateScatter(gameConfig.getSetting().isLateScatter());
            loadedSetting.setShears(gameConfig.getSetting().isShears());
            loadedSetting.setGodApple(gameConfig.getSetting().isGodApple());
            loadedSetting.setPearlDamage(gameConfig.getSetting().isEnderPearlDamage());
            loadedSetting.setChatBeforePvp(gameConfig.getSetting().isChatBeforePvp());
            loadedSetting.setNether(gameConfig.getSetting().isNether());
            loadedSetting.setBedBomb(gameConfig.getSetting().isBedBomb());
            loadedSetting.setSpeed1(gameConfig.getPotion().isSpeed1());
            loadedSetting.setSpeed2(gameConfig.getPotion().isSpeed2());
            loadedSetting.setStrength1(gameConfig.getPotion().isStrength1());
            loadedSetting.setStrength2(gameConfig.getPotion().isStrength2());
            loadedSetting.setPoison(gameConfig.getPotion().isPoison());
            loadedSetting.setInvisible(gameConfig.getPotion().isInvisible());
            loadedSetting.setEnabledScenarios(gameConfig.getScenarios());
            loadedSetting.setDef(gameConfig.isDefault());
            loadedSetting.setLoaded(gameConfig.isDefault());

            if (loadedSetting.isLoaded()) {
                settingToLoad = id;
            }
            this.gameSettingMap.put(id, loadedSetting);
        }
    }

    public void loadGame(UUID configId) {
        GameSetting loadedSetting = this.gameSettingMap.get(configId);
        if (loadedSetting == null) {
            log.warn("Failed to find game with ID '{}' in games list.", configId);
            return;
        }

        this.game = new Game(loadedSetting);

        scenarioService
                .getEnabledScenarios()
                .forEach(scenario -> scenarioService.disable(scenario, this, Bukkit.getConsoleSender(), false));

        loadedSetting.getEnabledScenarios().forEach(s -> {
            Scenario scenario = scenarioService.getScenario(s);
            if (scenario == null) {
                log.warn("Failed to find Scenario '{}' in scenarios list.", s);
                return;
            }

            scenarioService.enable(scenario, this, Bukkit.getConsoleSender(), false);
        });

        log.info("Loaded game ID: {}!", loadedSetting.getConfigId());
    }

    public void saveGame(GameSetting setting) {
        uhcConfig
                .getGameConfig()
                .put(
                        setting.getConfigId(),
                        new UHCConfig.GameConfig(
                                setting.getConfigName(),
                                setting.isDef(),
                                setting.getEnabledScenarios(),
                                new UHCConfig.Potion(
                                        setting.isSpeed1(),
                                        setting.isSpeed2(),
                                        setting.isStrength1(),
                                        setting.isStrength2(),
                                        setting.isPoison(),
                                        setting.isInvisible()),
                                new UHCConfig.Setting(
                                        setting.getTeamSize(),
                                        setting.getFinalHeal(),
                                        setting.getGracePeriod(),
                                        setting.getBorderSize(),
                                        setting.getFirstShrink(),
                                        setting.isLastBorderFlat(),
                                        setting.getAppleRate(),
                                        setting.isShears(),
                                        setting.isLateScatter(),
                                        setting.isGodApple(),
                                        setting.isPearlDamage(),
                                        setting.isChatBeforePvp(),
                                        setting.isNether(),
                                        setting.getNetherTime(),
                                        setting.isBedBomb()),
                                setting.getSavedBy(),
                                LocalDate.parse(setting.getSavedDate())));
        uhcConfig.save();
    }

    public void addGoldenHeadRecipe() {
        ShapedRecipe recipe = new ShapedRecipe(GOLDEN_HEAD_KEY, GoldenHead.getItem());
        recipe.shape("AAA", "ABA", "AAA");
        recipe.setIngredient('A', new ItemStack(Material.GOLD_INGOT));
        recipe.setIngredient('B', new ItemStack(Material.PLAYER_HEAD));
        Bukkit.addRecipe(recipe);
    }

    public void registerPlayerDeath(Player player) {
        Snapshot snapshot = new Snapshot(player.getUniqueId());
        snapshot.setLevel(player.getLevel());
        snapshot.setExp(player.getExp());
        snapshot.setHealth(player.getHealth());
        snapshot.setMaxHealth(PlayerUtils.getMaxHealth(player));
        snapshot.setItems(player.getInventory().getContents());
        snapshot.setArmors(player.getInventory().getArmorContents());
        snapshot.setLocation(player.getLocation());
        snapshot.setTeam(UHCUtils.getTeam(player));
        snapshot.getEffects().addAll(player.getActivePotionEffects());

        UHCPlayer.of(player).setSnapshot(snapshot);
    }

    public CompletableFuture<Location> findSafeScatterLocation(World world, int size) {
        int x = ThreadLocalRandom.current().nextInt(-size + 1, size - 1);
        int z = ThreadLocalRandom.current().nextInt(-size + 1, size - 1);

        return Utilities.highestBlockY(world, x, z).thenCompose(y -> {
            if (y <= 55 || y >= 80) {
                return findSafeScatterLocation(world, size);
            }
            return CompletableFuture.completedFuture(new Location(world, x + 0.5, y + 1, z + 0.5));
        });
    }

    /** Completes once the player has been moved, or the attempt has failed. */
    public CompletableFuture<Boolean> teleportToRandomLocation(Player player, int size) {
        World world = Bukkit.getWorld(registry.getUhcWorld());
        if (world == null) return CompletableFuture.completedFuture(false);

        int x = ThreadLocalRandom.current().nextInt(-size, size);
        int z = ThreadLocalRandom.current().nextInt(-size, size);
        Team team = UHCUtils.getTeam(player);

        return Utilities.highestBlockY(world, x, z)
                .thenCompose(y -> {
                    Location location = new Location(world, x + 0.5, y + 1, z + 0.5);
                    team.setScatterLocation(location);
                    // The player may have been falling while the chunk loaded.
                    return Schedulers.getEntityScheduler(player).execute(() -> player.setFallDistance(0))
                            .thenCompose(ignored -> player.teleportAsync(location));
                })
                .exceptionally(throwable -> {
                    log.error("Failed to teleport {} to a random location", player.getName(), throwable);
                    return false;
                });
    }

    /**
     * Marks the player dead and removes their team if nobody in it is left. Synchronized: on Canvas teammates, or the
     * last two teams, can die at the same time in different regions.
     *
     * @return whether this call removed the team
     */
    public synchronized boolean eliminate(UUID uuid, Team team) {
        registry.getPlayers().replace(uuid, false);
        return team.getMembers(true).isEmpty() && removeUnlessLast(teamService.getTeams(), team.getId());
    }

    /** The last team stays, so when the last two teams die together the one that died later still wins. */
    static <T> boolean removeUnlessLast(Map<Integer, T> teams, int id) {
        return teams.size() > 1 && teams.remove(id) != null;
    }

    public synchronized boolean checkWinner() {
        if (registry.getState() != GameState.INGAME) {
            return false;
        }

        Map<Integer, Team> teams = teamService.getTeams();
        if (teams.size() != 1) {
            return false;
        }

        this.game.stop();
        return true;
    }

    public void executeFinalHeal() {
        this.registry.getAlivePlayers().forEach(uuid -> {
            Player player = Bukkit.getPlayer(uuid);
            if (player != null) {
                Schedulers.getEntityScheduler(player).execute(() -> {
                    PlayerUtils.healPlayer(player);
                    player.setFoodLevel(20);
                });
            }
        });
        this.registry.setFinalHealHappened(true);
        PlayerUtils.playSound(Sound.ENTITY_EXPERIENCE_ORB_PICKUP);
        Utilities.broadcast(Message.GAME_FINAL_HEAL);

        Schedulers.getGlobalScheduler()
                .run(() -> Bukkit.getPluginManager().callEvent(new ScillaFinalHealEvent()));
    }

    public void endGracePeriod() {
        this.registry.setPvpEnabled(true);

        PlayerUtils.playSound(Sound.ENTITY_EXPERIENCE_ORB_PICKUP);
        Utilities.broadcast(Message.GAME_PVP_ENABLED);

        if (!this.game.getSetting().isChatBeforePvp() && this.registry.isChatMuted()) {
            this.registry.setChatMuted(false);
            Utilities.broadcast(Message.GAME_CHAT_UNMUTED);
        }

        Schedulers.getGlobalScheduler()
                .runLater(() -> Bukkit.getPluginManager().callEvent(new ScillaGracePeriodEndEvent()), 1L);
    }

    public Optional<CombatLogger> findCombatLogger(Player player) {
        if (player == null) {
            return Optional.empty();
        }

        return registry.getCombatLoggers().values().stream()
                .filter(combatLogger -> combatLogger.getPlayerUniqueId().equals(player.getUniqueId()))
                .findFirst();
    }

    public void disqualifyPlayer(UUID uuid) {
        Profile profile = profileService.getProfile(uuid);
        Team team =
                UHCPlayer.of(uuid).getSnapshot().getTeam();

        eliminate(uuid, team);
        profile.getStats(StatType.DEATHS).increase();

        int kills = UHCPlayer.of(uuid).getGameKills();
        Utilities.broadcast(DeathMessageFormatter.formatDisqualify(profile.getName(), kills));
        checkWinner();
    }
}
