package org.hanayori.scilla.listener;

import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.ItemStack;
import org.hanayori.aster.component.DependsOn;
import org.hanayori.aster.component.PostInit;
import org.hanayori.aster.component.Service;
import org.hanayori.aster.schedule.Schedulers;
import org.hanayori.scilla.Scilla;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.game.GameState;
import org.hanayori.scilla.game.registry.GameRegistry;
import org.hanayori.scilla.scenario.ScenarioService;
import org.hanayori.scilla.config.ConfigService;
import org.hanayori.scilla.config.impl.MainConfig;
import org.hanayori.scilla.manager.PracticeService;
import org.hanayori.scilla.provider.hotbar.HotBar;
import org.hanayori.scilla.task.StartTask;
import org.hanayori.scilla.utils.GoldenHead;
import org.hanayori.scilla.utils.LocationEx;
import org.hanayori.scilla.utils.Metadata;
import org.hanayori.scilla.utils.PlayerUtils;
import org.hanayori.aster.util.text.TextUtil;
import org.hanayori.scilla.utils.UHCUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@DependsOn(ConfigService.class)
@Service
@RequiredArgsConstructor
public class PlayerListener implements Listener {

    private final GameService gameService;
    private final ScenarioService scenarioService;
    private final PracticeService practiceService;
    private final MainConfig mainConfig;
    private final HotBar hotBar;

    private List<String> joinMessage;

    private boolean autoStart;
    private int autoStartTime;
    private int minPlayers;

    @PostInit
    public void onPostInit() {
        this.joinMessage = mainConfig.getJoinMessage();

        this.autoStart = mainConfig.getAutoStart().isEnabled();
        this.autoStartTime = mainConfig.getAutoStart().getTimer();
        this.minPlayers = mainConfig.getAutoStart().getMinPlayers();
    }

    private boolean isGameStarted() {
        GameState state = gameService.getRegistry().getState();
        return state == GameState.INGAME || state == GameState.ENDING;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        if (isGameStarted()) return;

        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();

        event.joinMessage(null);

        PlayerUtils.clear(player);
        LocationEx.LOBBY.teleport(player);

        GameRegistry registry = gameService.getRegistry();
        registry.getPlayers().putIfAbsent(uuid, true);

        handleJoinMessage(player);
        hotBar.apply(player);

        if (autoStart
                && registry.getStartTask() == null
                && registry.getPlayers().size() >= minPlayers) {
            if (autoStartTime <= 60 && practiceService.isOpened()) {
                practiceService.setOpened(false, Bukkit.getConsoleSender());
            }

            StartTask task = new StartTask(autoStartTime, false);
            task.run(true, 20L);
            registry.setStartTask(task);
            PlayerUtils.playSound(Sound.UI_BUTTON_CLICK);
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        if (isGameStarted()) return;

        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();

        event.quitMessage(null);

        GameRegistry registry = gameService.getRegistry();
        practiceService.getPlayers().remove(uuid);
        registry.getPlayersToScatter().remove(uuid);
        registry.getPlayers().remove(uuid);
        Metadata.clearPlayer(uuid);
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        if (isGameStarted()) return;

        if (event.getPlayer().getGameMode() != GameMode.CREATIVE) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        if (isGameStarted()) return;

        if (event.getPlayer().getGameMode() != GameMode.CREATIVE) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onEntityPickupItem(EntityPickupItemEvent event) {
        if (isGameStarted()) return;

        if (event.getEntity() instanceof Player player && player.getGameMode() != GameMode.CREATIVE) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerDropItem(PlayerDropItemEvent event) {
        if (isGameStarted()) return;

        if (event.getPlayer().getGameMode() != GameMode.CREATIVE) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onEntityDamage(EntityDamageEvent event) {
        if (isGameStarted()) return;

        if (event.getEntity() instanceof Player player && !practiceService.isInPractice(player)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (isGameStarted()) return;

        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        Player damager = resolvePlayerDamager(event.getDamager());
        if (damager != null && (!practiceService.isInPractice(player) || !practiceService.isInPractice(damager))) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onPrepareItemCraft(PrepareItemCraftEvent event) {
        if (isGameStarted()) return;

        event.getInventory().setResult(new ItemStack(Material.AIR));
    }

    @EventHandler(ignoreCancelled = true)
    public void onFoodLevelChange(FoodLevelChangeEvent event) {
        if (isGameStarted()) return;

        event.setCancelled(true);
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        if (isGameStarted()) return;

        Player player = event.getEntity();
        Player killer = player.getKiller();
        if (!practiceService.isInPractice(player)) {
            return;
        }

        event.setDroppedExp(0);
        event.getDrops().clear();

        practiceService.broadcastDeathMessage(event);
        if (killer != null) {
            killer.getInventory().addItem(GoldenHead.getItem());
        }

        event.deathMessage(null);

        Schedulers.getGlobalScheduler().runLater(() -> player.spigot().respawn(), 5L);
    }

    @EventHandler
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        if (isGameStarted()) return;

        Player player = event.getPlayer();
        if (!practiceService.isInPractice(player)) {
            return;
        }

        practiceService.getPlayers().remove(player.getUniqueId());
        event.setRespawnLocation(LocationEx.LOBBY.getLocation());

        Schedulers.getGlobalScheduler().runLater(() -> hotBar.apply(player), 5L);
    }

    private Player resolvePlayerDamager(Entity entity) {
        if (entity instanceof Player player) {
            return player;
        }
        if (entity instanceof Projectile projectile && projectile.getShooter() instanceof Player shooter) {
            return shooter;
        }
        return null;
    }

    private void handleJoinMessage(Player player) {
        List<String> scenarios = new ArrayList<>();
        scenarioService.getEnabledScenarios().forEach(scenario -> scenarios.add(scenario.getName()));
        TagResolver tagResolver = TagResolver.builder()
                .resolvers(
                        Placeholder.parsed("player", player.getName()),
                        Placeholder.parsed("host", gameService.getRegistry().getHostName()),
                        Placeholder.parsed(
                                "version",
                                Scilla.getInstance().getPluginMeta().getVersion()),
                        Placeholder.parsed(
                                "border",
                                String.valueOf(
                                        gameService.getGame().getSetting().getBorderSize())),
                        Placeholder.parsed("type", UHCUtils.getGameType()),
                        Placeholder.parsed(
                                "scenario",
                                Arrays.toString(scenarios.toArray())
                                        .replace("[", "")
                                        .replace("]", "")))
                .build();

        joinMessage.forEach(message -> player.sendMessage(TextUtil.colorize(message, tagResolver)));
    }
}
