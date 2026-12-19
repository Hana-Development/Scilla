package org.hanayori.scilla.task;

import org.hanayori.aster.component.Inject;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.config.impl.MainConfig;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.Utilities;

public class AnnounceTask extends AbstractScheduleTask {

    @Inject
    private GameService gameService;

    @Inject
    private MainConfig mainConfig;

    private int interval;

    @Override
    public Runnable tick() {
        return () -> {
            if (gameService.getRegistry().getPlayers().isEmpty()) return;

            decrementSeconds();

            if (getSeconds() == 0) {
                setSeconds(interval);

                int required = mainConfig.getAutoStart().getMinPlayers()
                        - gameService.getRegistry().getPlayers().size();
                Utilities.broadcast(Message.AUTOSTART_ANNOUNCE_MESSAGE.replace("<required>", String.valueOf(required)));
            }

            AbstractScheduleTask task = gameService.getRegistry().getStartTask();
            if (task != null) {
                cancel();
            }
        };
    }

    @Override
    public void onStart() {
        interval = mainConfig.getAutoStart().getAnnounce().getInterval();
        setSeconds(interval);
    }
}
