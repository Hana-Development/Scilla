package org.hanayori.scilla.task;

import org.hanayori.scilla.Scilla;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.config.impl.MainConfig;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.Utilities;

public class AnnounceTask extends AbstractScheduleTask {

    private int interval;

    @Override
    public Runnable tick() {
        return () -> {
            GameService gameService = Scilla.getService(GameService.class);
            if (gameService.getRegistry().getPlayers().isEmpty()) return;

            decrementSeconds();

            if (getSeconds() == 0) {
                setSeconds(interval);

                int required = Scilla.getService(MainConfig.class).getAutoStart().getMinPlayers()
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
        interval = Scilla.getService(MainConfig.class).getAutoStart().getAnnounce().getInterval();
        setSeconds(interval);
    }
}
