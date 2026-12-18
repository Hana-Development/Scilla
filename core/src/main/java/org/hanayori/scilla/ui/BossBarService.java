package org.hanayori.scilla.ui;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.hanayori.aster.component.PostInit;
import org.hanayori.aster.component.PreDestroy;
import org.hanayori.aster.component.Service;
import org.hanayori.aster.schedule.Schedulers;
import org.hanayori.aster.util.text.TextUtil;
import org.hanayori.scilla.config.impl.MessageConfig;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.scenario.ScenarioService;
import org.hanayori.scilla.scenario.impl.NoCleanScenario;
import org.hanayori.scilla.team.Team;
import org.hanayori.scilla.utils.UHCUtils;
import org.hanayori.scilla.utils.cooldown.CombatCooldown;
import org.hanayori.scilla.utils.cooldown.PlayerCooldown;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class BossBarService implements Listener {

    private static final long UPDATE_INTERVAL_TICKS = 20L;

    private final GameService gameService;
    private final ScenarioService scenarioService;
    private final MessageConfig messageConfig;

    private final Map<UUID, BossBar> noCleanBars = new ConcurrentHashMap<>();
    private final Map<UUID, BossBar> dndBars = new ConcurrentHashMap<>();
    private ScheduledTask updateTask;

    @PostInit
    public void onPostInit() {
        this.updateTask = Schedulers.getGlobalScheduler()
                .runTimer(this::updateAll, UPDATE_INTERVAL_TICKS, UPDATE_INTERVAL_TICKS);
    }

    @PreDestroy
    public void onPreDestroy() {
        if (this.updateTask != null) {
            this.updateTask.cancel();
            this.updateTask = null;
        }
        clearAllBars();
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        hideBar(player, noCleanBars);
        hideBar(player, dndBars);
    }

    public void updateAll() {
        Collection<? extends Player> online = Bukkit.getOnlinePlayers();
        if (online.isEmpty()) {
            return;
        }

        boolean noCleanEnabled = scenarioService.isEnabled("No Clean");
        boolean dndEnabled = scenarioService.isEnabled("Do Not Disturb");

        if (!noCleanEnabled && !dndEnabled) {
            if (!noCleanBars.isEmpty() || !dndBars.isEmpty()) {
                clearAllBars();
            }
            return;
        }

        for (Player player : online) {
            updateNoClean(player, noCleanEnabled);
            updateDnd(player, dndEnabled);
        }
    }

    private void updateNoClean(Player player, boolean enabled) {
        if (!enabled) {
            hideBar(player, noCleanBars);
            return;
        }

        PlayerCooldown cooldown =
                ((NoCleanScenario) scenarioService.getScenario("No Clean")).getNoCleanCooldown();
        long remaining = cooldown.getCooldown(player);
        if (remaining <= 0L) {
            hideBar(player, noCleanBars);
            return;
        }

        MessageConfig.Scenario scenario = messageConfig.getScenario();
        String template = scenario != null && scenario.getNoClean() != null
                ? scenario.getNoClean().getBossBar()
                : null;
        if (template == null || template.isEmpty()) {
            hideBar(player, noCleanBars);
            return;
        }

        String formatted = formatNoCleanTitle(template, formatWholeSeconds(remaining));
        float progress = calculateProgress(remaining, cooldown.getDefaultCooldown());
        showOrUpdateBar(player, noCleanBars, TextUtil.colorize(formatted), progress, BossBar.Color.GREEN);
    }

    private void updateDnd(Player player, boolean enabled) {
        if (!enabled) {
            hideBar(player, dndBars);
            return;
        }

        Team team = UHCUtils.getTeam(player);
        if (team == null) {
            hideBar(player, dndBars);
            return;
        }

        CombatCooldown cooldown = team.getCombatCooldown();
        if (cooldown == null) {
            hideBar(player, dndBars);
            return;
        }

        long remaining = cooldown.getCooldown(team);
        if (remaining <= 0L) {
            hideBar(player, dndBars);
            return;
        }

        MessageConfig.Scenario scenario = messageConfig.getScenario();
        String template = scenario != null && scenario.getDoNotDisturb() != null
                ? scenario.getDoNotDisturb().getBossBar()
                : null;
        if (template == null || template.isEmpty()) {
            hideBar(player, dndBars);
            return;
        }

        String formatted = formatDndTitle(
                template,
                formatWholeSeconds(remaining),
                resolveLinkedName(cooldown.getTeam()));
        float progress = calculateProgress(remaining, cooldown.getDefaultCooldown());
        showOrUpdateBar(player, dndBars, TextUtil.colorize(formatted), progress, BossBar.Color.RED);
    }

    private String resolveLinkedName(@Nullable Team linked) {
        if (linked == null) {
            return "Unknown";
        }
        boolean isTeam = gameService.getGame() != null
                && gameService.getGame().getSetting().getTeamSize() > 1;
        if (isTeam) {
            return "Team #" + linked.getId();
        }
        List<UUID> members = linked.getMembers(false);
        if (!members.isEmpty()) {
            UUID first = members.getFirst();
            Player target = Bukkit.getPlayer(first);
            if (target != null) {
                return target.getName();
            }
            String offlineName = Bukkit.getOfflinePlayer(first).getName();
            if (offlineName != null) {
                return offlineName;
            }
        }
        return "Team #" + linked.getId();
    }

    private void showOrUpdateBar(
            Player player, Map<UUID, BossBar> bars, Component title, float progress, BossBar.Color color) {
        BossBar bar = bars.get(player.getUniqueId());
        if (bar == null) {
            bar = BossBar.bossBar(title, progress, color, BossBar.Overlay.PROGRESS);
            bars.put(player.getUniqueId(), bar);
            player.showBossBar(bar);
        } else {
            bar.name(title);
            bar.progress(progress);
        }
    }

    private void hideBar(Player player, Map<UUID, BossBar> bars) {
        BossBar bar = bars.remove(player.getUniqueId());
        if (bar != null) {
            player.hideBossBar(bar);
        }
    }

    private void clearAllBars() {
        clearMap(noCleanBars);
        clearMap(dndBars);
    }

    private void clearMap(Map<UUID, BossBar> bars) {
        for (Map.Entry<UUID, BossBar> entry : bars.entrySet()) {
            Player player = Bukkit.getPlayer(entry.getKey());
            if (player != null) {
                player.hideBossBar(entry.getValue());
            }
        }
        bars.clear();
    }

    static float calculateProgress(long remainingMillis, long totalMillis) {
        if (totalMillis <= 0L || remainingMillis <= 0L) {
            return 0.0f;
        }
        return Math.min(1.0f, Math.max(0.0f, (float) remainingMillis / (float) totalMillis));
    }

    static String formatWholeSeconds(long remainingMillis) {
        return String.valueOf(Math.max(0L, (remainingMillis + 999L) / 1000L));
    }

    static String formatNoCleanTitle(String template, String formattedTime) {
        return template.replace("<time>", formattedTime);
    }

    static String formatDndTitle(String template, String formattedTime, @Nullable String linkedName) {
        String result = template.replace("<time>", formattedTime);
        if (linkedName != null) {
            result = result.replace("<linked>", linkedName);
        }
        return result;
    }
}
