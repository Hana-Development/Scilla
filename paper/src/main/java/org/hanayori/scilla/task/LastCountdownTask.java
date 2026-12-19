package org.hanayori.scilla.task;

import org.bukkit.Sound;
import org.hanayori.aster.component.Inject;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.config.impl.MainConfig;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.PlayerUtils;
import org.hanayori.scilla.utils.TimeFormatUtils;
import org.hanayori.scilla.utils.Utilities;

public class LastCountdownTask extends AbstractScheduleTask {

    @Inject
    private MainConfig mainConfig;

    @Inject
    private GameService gameService;

    @Override
    public Runnable tick() {
        return () -> {
            decrementSeconds();

            if (getSeconds() == 0) {
                cancel();
                return;
            }

            if (isImportanceSeconds(getSeconds())) {
                PlayerUtils.playSound(Sound.ENTITY_EXPERIENCE_ORB_PICKUP);
                Utilities.broadcast(Message.START_TIME.replace("<time>", TimeFormatUtils.formatTimeUnit(getSeconds())));
            }
        };
    }

    @Override
    public void onStart() {
        setSeconds(mainConfig.getStabilizeSeconds());
    }

    @Override
    public void onCancel() {
        gameService.getGame().start();
    }
}
