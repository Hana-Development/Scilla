package org.hanayori.scilla.task;

import lombok.Getter;
import org.bukkit.Bukkit;
import org.hanayori.aster.schedule.Schedulers;
import org.hanayori.scilla.Scilla;
import org.hanayori.scilla.config.impl.MainConfig;
import org.hanayori.scilla.utils.Message;
import org.hanayori.aster.util.text.TextUtil;
import org.hanayori.scilla.utils.TimeFormatUtils;
import org.hanayori.scilla.utils.Utilities;

@Getter
public class RebootTask extends AbstractScheduleTask {

    @Override
    public Runnable tick() {
        return () -> {
            decrementSeconds();

            if (getSeconds() == 0) {
                cancel();
                return;
            }

            if (isImportanceSeconds(getSeconds())) {
                sendCountdownMessage();

                if (getSeconds() == 5) {
                    Schedulers.getGlobalScheduler()
                            .run(() -> Bukkit.getOnlinePlayers()
                                    .forEach(player -> player.kick(TextUtil.colorize("<red>The game has been ended!"))));
                }
            }
        };
    }

    @Override
    public void onStart() {
        setSeconds(60);
        sendCountdownMessage();

        MainConfig config = Scilla.getService(MainConfig.class);
        config.getWorld().setLoaded(false);
        config.getWorld().setPlayed(true);
    }

    @Override
    public void onCancel() {
        Schedulers.getGlobalScheduler().run(() -> Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "stop"));
    }

    private void sendCountdownMessage() {
        Utilities.broadcast(Message.REBOOT_TIME.replace("<time>", TimeFormatUtils.formatTimeUnit(getSeconds())));
    }
}
