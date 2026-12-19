package org.hanayori.scilla.listener;

import org.hanayori.scilla.game.UHCPlayer;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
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
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.ItemStack;
import org.hanayori.aster.component.DependsOn;
import org.hanayori.aster.component.PostInit;
import org.hanayori.aster.component.Service;
import org.hanayori.aster.schedule.Schedulers;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.game.GameState;
import org.hanayori.scilla.game.registry.GameRegistry;
import org.hanayori.scilla.config.ConfigService;
import org.hanayori.scilla.config.impl.MainConfig;
import org.hanayori.scilla.practice.PracticeService;
import org.hanayori.scilla.ui.hotbar.HotBar;
import org.hanayori.scilla.task.StartTask;
import org.hanayori.scilla.utils.GoldenHead;
import org.hanayori.scilla.utils.LocationEx;
import org.hanayori.scilla.utils.PlayerUtils;
import org.hanayori.scilla.utils.Tasks;

import java.util.UUID;

@DependsOn(ConfigService.class)
@Service
@RequiredArgsConstructor
public class PlayerListener implements Listener {

    private final GameService gameService;
    private final PracticeService practiceService;
    private final MainConfig mainConfig;
    private final HotBar hotBar;

    private boolean autoStart;
    private int autoStartTime;
    private int minPlayers;

    @PostInit
    public void onPostInit() {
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

        hotBar.apply(player);

        tryAutoStart(registry);
    }

    /** Synchronized: on Canvas two players can join at the same time in different regions. */
    private synchronized void tryAutoStart(GameRegistry registry) {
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
        UHCPlayer.remove(uuid);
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

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onGoldenHeadConsume(PlayerItemConsumeEvent event) {
        ItemStack item = event.getItem();
        if (GoldenHead.isGoldenHead(item)) {
            event.getPlayer().setCooldown(item, 200); // 10 seconds
        }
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
            Tasks.onEntity(killer, () -> killer.getInventory().addItem(GoldenHead.getItem()));
        }

        event.deathMessage(null);

        Schedulers.getEntityScheduler(player).runLater(() -> player.spigot().respawn(), 5L);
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

        Schedulers.getEntityScheduler(player).runLater(() -> hotBar.apply(player), 5L);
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
}
