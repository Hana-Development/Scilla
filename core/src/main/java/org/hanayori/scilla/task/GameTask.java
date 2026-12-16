package org.hanayori.scilla.task;

import lombok.Getter;
import org.bukkit.Bukkit;
import org.hanayori.aster.schedule.Schedulers;
import org.hanayori.scilla.Scilla;
import org.hanayori.scilla.api.event.ScillaMinuteEvent;
import org.hanayori.scilla.game.ConfigType;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.game.GameState;
import org.hanayori.scilla.game.registry.GameRegistry;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.TimeFormatUtils;
import org.hanayori.scilla.utils.Utilities;

@Getter
public class GameTask extends AbstractScheduleTask {

    @Override
    public Runnable tick() {
        return () -> {
            GameService gameService = Scilla.getService(GameService.class);
            GameRegistry registry = gameService.getRegistry();
            if (registry.getState() == GameState.ENDING) {
                cancel();
                return;
            }

            incrementSeconds();

            if (getSeconds() == 30) {
                registry.setDamage(true);
            }

            int finalHealTime = gameService.getGame().getSetting().getFinalHeal() * 60;
            sendCountdown(finalHealTime, ConfigType.FINAL_HEAL);

            if (getSeconds() == finalHealTime) {
                if (!registry.isFinalHealHappened()) {
                    gameService.executeFinalHeal();
                }
            }

            int graceTime = gameService.getGame().getSetting().getGracePeriod() * 60;
            sendCountdown(graceTime, ConfigType.GRACE_PERIOD);

            if (getSeconds() == graceTime) {
                if (!registry.isPvpEnabled()) {
                    gameService.endGracePeriod();
                }
            }

            if (getSeconds() % 60 == 0) {
                Schedulers.getGlobalScheduler()
                        .runLater(
                                () -> Bukkit.getPluginManager().callEvent(new ScillaMinuteEvent(getSeconds() / 60)),
                                1L);
            }
        };
    }

    private void sendCountdown(int targetSeconds, ConfigType configType) {
        int remaining = targetSeconds - getSeconds();

        if (remaining == 600
                || remaining == 300
                || remaining == 60
                || remaining == 30
                || remaining == 10
                || (remaining <= 5 && remaining > 0)) {
            if (configType == ConfigType.GRACE_PERIOD) {
                Utilities.broadcast(
                        Message.GRACE_PERIOD_TIME.replace("<time>", TimeFormatUtils.formatTimeUnit(remaining)));
            } else {
                Utilities.broadcast(
                        Message.FINAL_HEAL_TIME.replace("<time>", TimeFormatUtils.formatTimeUnit(remaining)));
            }
        }
    }

    @Override
    public void onStart() {
        setSeconds(0);
        Utilities.broadcast(Message.GAME_STATED);
    }
}
