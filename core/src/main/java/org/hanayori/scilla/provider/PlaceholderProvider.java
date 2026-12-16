package org.hanayori.scilla.provider;

import lombok.experimental.UtilityClass;
import org.bukkit.entity.Player;
import org.hanayori.scilla.Scilla;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.game.GameSetting;
import org.hanayori.scilla.game.registry.GameRegistry;
import org.hanayori.scilla.scenario.ScenarioService;
import org.hanayori.scilla.task.AbstractScheduleTask;
import org.hanayori.scilla.team.Team;
import org.hanayori.scilla.config.impl.ScoreboardConfig;
import org.hanayori.scilla.hook.PluginHookService;
import org.hanayori.scilla.hook.impl.chunky.ChunkyHook;
import org.hanayori.scilla.manager.border.BorderService;
import org.hanayori.scilla.scenario.impl.NoCleanScenario;
import org.hanayori.scilla.task.BorderTask;
import org.hanayori.scilla.utils.KeyEx;
import org.hanayori.scilla.utils.Metadata;
import org.hanayori.scilla.utils.TimeFormatUtils;
import org.hanayori.scilla.utils.UHCUtils;
import org.hanayori.scilla.utils.cooldown.CombatCooldown;
import org.hanayori.scilla.utils.cooldown.PlayerCooldown;

import java.util.HashMap;
import java.util.Map;

@UtilityClass
public class PlaceholderProvider {

    public Map<String, String> buildPlaceholders(Player player) {
        Map<String, String> map = new HashMap<>();
        if (player == null) {
            return map;
        }

        GameService gameService = Scilla.getService(GameService.class);
        ScenarioService scenarioService = Scilla.getService(ScenarioService.class);
        BorderService borderService = Scilla.getService(BorderService.class);
        PluginHookService pluginHookService = Scilla.getService(PluginHookService.class);
        GameRegistry registry = gameService.getRegistry();

        int aliveCount = 0;
        for (Boolean alive : registry.getPlayers().values()) {
            if (Boolean.TRUE.equals(alive)) {
                aliveCount++;
            }
        }

        map.put("players", String.valueOf(aliveCount));
        map.put("total_players", String.valueOf(registry.getPlayers().size()));
        map.put("host", String.valueOf(registry.getHostName()));
        map.put("border", String.valueOf(gameService.getGame().getSetting().getBorderSize()));
        map.put("game_type", UHCUtils.getGameType());
        map.put("shrink_in", getShrinkIn(gameService, borderService));
        map.put("game_timer", getTaskTimer(registry.getGameTask()));
        map.put("game_time", getTaskTimer(registry.getGameTask()));
        map.put("reboot_timer", getTaskTimer(registry.getRebootTask()));
        map.put("reboot_time", getTaskTimer(registry.getRebootTask()));
        map.put("kills", String.valueOf(UHCUtils.getGameKills(player)));

        Team team = UHCUtils.getTeam(player);
        if (team != null) {
            map.put("team_kills", String.valueOf(team.getTeamKills()));
        }

        ScoreboardConfig.Placeholder placeholder =
                Scilla.getService(ScoreboardConfig.class).getScoreboard().getPlaceholder();
        map.put("start_timer", placeholder.getStartTime().replace("<time>", getTaskTimer(registry.getStartTask())));

        if (scenarioService.isEnabled("No Clean")) {
            PlayerCooldown cooldown =
                    Metadata.provideForPlayer(player.getUniqueId()).getOrNull(NoCleanScenario.NO_CLEAN_KEY);
            if (cooldown != null) {
                map.put("no_clean", placeholder.getNoClean().replace("<time>", cooldown.getCooldownMillis(player)));
            }
        }

        if (team != null && scenarioService.isEnabled("Do Not Disturb")) {
            CombatCooldown cooldown = team.getStorage().getOrNull(KeyEx.COMBAT_COOLDOWN_KEY);
            if (cooldown != null) {
                Team linked = cooldown.getTeam();
                String time = cooldown.getCooldownMillis(team);
                map.put(
                        "dnd",
                        placeholder
                                .getDoNotDisturb()
                                .replace("<linked>", String.valueOf(linked.getId()))
                                .replace("<time>", time));
            }
        }

        ChunkyHook chunkyHook = pluginHookService.getChunkyHook();
        if (!chunkyHook.isCompleted()) {
            map.put("world", String.valueOf(chunkyHook.getWorld()));
            map.put("chunks", String.valueOf(chunkyHook.getChunks()));
            map.put("progress", String.valueOf(chunkyHook.getProgress()));
        }

        int totalPlayers = registry.getPlayers().size();
        int scatterPercent = totalPlayers == 0
                ? 0
                : Math.round((float) registry.getPlayersScattered().size() / totalPlayers * 100);
        map.put("scatter_percentage", scatterPercent + "%");

        return map;
    }

    private String getTaskTimer(AbstractScheduleTask task) {
        if (task == null) {
            return "0:00";
        }
        return TimeFormatUtils.formatSeconds(task.getSeconds());
    }

    private String getShrinkIn(GameService gameService, BorderService borderService) {
        GameSetting setting = gameService.getGame().getSetting();
        if (setting.getBorderSize() == borderService.getAllowedBorderSizes()[0]) {
            return "Last";
        }

        BorderTask borderTask = (BorderTask) gameService.getRegistry().getBorderTask();
        if (borderTask == null) {
            return "0s";
        }

        int time = borderTask.getSeconds();
        int firstShrinkTime = setting.getFirstShrink() * 60;
        int remainingTime = gameService.getRegistry().isFirstShrunk() ? time : firstShrinkTime - time;

        if (remainingTime < 60) {
            return remainingTime + "s";
        } else {
            return ((remainingTime / 60) + 1) + "m";
        }
    }
}
