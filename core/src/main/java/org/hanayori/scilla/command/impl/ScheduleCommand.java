package org.hanayori.scilla.command.impl;

import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.hanayori.aster.command.CommandActor;
import org.hanayori.aster.command.annotation.Command;
import org.hanayori.aster.command.annotation.CommandPermission;
import org.hanayori.aster.component.Service;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.game.registry.GameRegistry;
import org.hanayori.scilla.config.impl.MainConfig;
import org.hanayori.scilla.practice.PracticeService;
import org.hanayori.scilla.task.StartTask;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.TimeFormatUtils;

import java.util.Calendar;
import java.util.TimeZone;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class ScheduleCommand {

    private final GameService gameService;
    private final PracticeService practiceService;
    private final MainConfig mainConfig;

    @Command({"schedule", "autostart"})
    @CommandPermission("scilla.command.schedule")
    public void onCommand(CommandActor actor, String time) {
        GameRegistry registry = gameService.getRegistry();
        StartTask startTask = (StartTask) registry.getStartTask();

        if (time.equalsIgnoreCase("cancel")) {
            if (startTask == null) {
                actor.reply("<#74D2ED>" + Message.SCHEDULE_NO_SCHEDULE);
            } else {
                startTask.remove();
                registry.setStartTask(null);
                actor.reply("<#74D2ED>" + Message.SCHEDULE_CANCEL);
            }

            return;
        }

        boolean force = false;
        if (startTask != null) {
            if (startTask.isForce()) {
                actor.reply("<#74D2ED>" + Message.SCHEDULE_ALREADY_SET);
                return;
            }

            force = true;
        }

        if (time.startsWith("@")) {
            Pattern pattern = Pattern.compile("@(\\d+)(?::(\\d+))?");
            Matcher matcher = pattern.matcher(time);

            int hour = 0;
            int minute = 0;

            if (matcher.find()) {
                hour = Integer.parseInt(matcher.group(1));
                String minuteStr = matcher.group(2);
                if (minuteStr != null) {
                    minute = Integer.parseInt(minuteStr);
                }
            }

            TimeZone timeZone = TimeZone.getTimeZone(registry.getZoneId());
            Calendar now = Calendar.getInstance(timeZone);
            Calendar targetTime = Calendar.getInstance(timeZone);
            targetTime.set(Calendar.HOUR_OF_DAY, hour);
            targetTime.set(Calendar.MINUTE, minute);
            targetTime.set(Calendar.SECOND, 0);

            if (targetTime.before(now)) {
                targetTime.add(Calendar.DATE, 1);
            }

            long inputTime = targetTime.getTimeInMillis() - now.getTimeInMillis();

            setStartTimer(actor, inputTime, registry, force);
            return;
        }

        long inputTime = TimeFormatUtils.handleParseTime(time);
        if (inputTime > -1L) {
            setStartTimer(actor, inputTime, registry, force);
        }
    }

    private void setStartTimer(CommandActor actor, long inputTime, GameRegistry registry, boolean force) {
        int seconds = Math.toIntExact(inputTime / 1000);

        if (seconds < 10) {
            actor.reply("<#74D2ED>" + Message.SCHEDULE_MINIMUM);
            return;
        }

        StartTask task;
        if (force) {
            task = (StartTask) registry.getStartTask();
            if (task != null) {
                task.remove();
            }
        }

        task = new StartTask(seconds, true);
        registry.setStartTask(task);
        task.run(true, 20L);

        actor.reply("<#74D2ED>" + Message.SCHEDULE_SET.replace("<time>", TimeFormatUtils.formatTimeMillis(inputTime)));

        if (seconds <= (mainConfig.getWhitelistOffBefore() * 60)) {
            if (registry.isWhitelist()) {
                registry.setWhitelist(Bukkit.getConsoleSender(), false);
            }
            if (seconds <= 60) {
                if (practiceService.isOpened()) {
                    practiceService.setOpened(false, Bukkit.getConsoleSender());
                }
            }
        }
    }
}
