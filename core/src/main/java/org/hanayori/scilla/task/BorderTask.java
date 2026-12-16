package org.hanayori.scilla.task;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.Sound;
import org.hanayori.scilla.Scilla;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.game.GameState;
import org.hanayori.scilla.manager.border.BorderService;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.PlayerUtils;
import org.hanayori.scilla.utils.TimeFormatUtils;
import org.hanayori.scilla.utils.Utilities;

@Getter
@Setter
public class BorderTask extends AbstractScheduleTask {

    private boolean forceShrink;
    private int size;

    private GameService gameService() {
        return Scilla.getService(GameService.class);
    }

    private BorderService borderService() {
        return Scilla.getService(BorderService.class);
    }

    @Override
    public Runnable tick() {
        return () -> {
            if (!shouldContinue()) {
                cancel();
                return;
            }

            if (!gameService().getRegistry().isFirstShrunk()) {
                handleFirstShrink();
            } else {
                handleRegularShrink();
            }
        };
    }

    @Override
    public void onStart() {
        setSeconds(0);
        forceShrink = false;
    }

    private boolean shouldContinue() {
        return gameService().getRegistry().isCanShrink()
                && gameService().getRegistry().getState() != GameState.ENDING;
    }

    private void handleFirstShrink() {
        incrementSeconds();

        int firstShrinkTime = gameService().getGame().getSetting().getFirstShrink() * 60;

        if (isImportantSecondFirstShrink(firstShrinkTime)) {
            PlayerUtils.playSound(Sound.BLOCK_NOTE_BLOCK_HARP);
            createBorderMessageFirstShrink(firstShrinkTime);
        }

        if (getSeconds() == firstShrinkTime) {
            gameService().getRegistry().setFirstShrunk(true);
            BorderService borderService = borderService();
            setSeconds(borderService.getBorderInterval() * 60);
            if (forceShrink) {
                borderService.handleStartSeconds(size);
                forceShrink = false;
            } else {
                borderService.handleStartSeconds(borderService.getNextBorder());
            }
            PlayerUtils.playSound(Sound.ENTITY_EXPERIENCE_ORB_PICKUP);
        }
    }

    private boolean isImportantSecondFirstShrink(int firstShrinkTime) {
        return getSeconds() == firstShrinkTime - 60
                || getSeconds() == firstShrinkTime - 30
                || getSeconds() == firstShrinkTime - 10
                || getSeconds() == firstShrinkTime - 5
                || getSeconds() == firstShrinkTime - 4
                || getSeconds() == firstShrinkTime - 3
                || getSeconds() == firstShrinkTime - 2
                || getSeconds() == firstShrinkTime - 1;
    }

    private void createBorderMessageFirstShrink(int firstShrinkTime) {
        int shrinkIn = firstShrinkTime - getSeconds();
        Utilities.broadcast(Message.BORDER_SHRINKING_TIME
                .replace("<size>", forceShrink ? String.valueOf(size) : String.valueOf(borderService().getNextBorder()))
                .replace("<time>", TimeFormatUtils.formatTimeUnit(shrinkIn)));
    }

    private void handleRegularShrink() {
        decrementSeconds();

        if (isImportantSecondRegularShrink(getSeconds())) {
            PlayerUtils.playSound(Sound.BLOCK_NOTE_BLOCK_HARP);
            createBorderMessageRegularShrink(getSeconds());
        }

        if (getSeconds() == 0) {
            BorderService borderService = borderService();
            setSeconds(borderService.getBorderInterval() * 60);
            if (forceShrink) {
                borderService.handleStartSeconds(size);
                forceShrink = false;
            } else {
                borderService.handleStartSeconds(borderService.getNextBorder());
            }
            PlayerUtils.playSound(Sound.ENTITY_EXPERIENCE_ORB_PICKUP);
        }
    }

    private boolean isImportantSecondRegularShrink(int seconds) {
        return seconds == 240
                || seconds == 180
                || seconds == 120
                || seconds == 60
                || seconds == 30
                || seconds == 10
                || seconds == 5
                || seconds == 4
                || seconds == 3
                || seconds == 2
                || seconds == 1;
    }

    private void createBorderMessageRegularShrink(int seconds) {
        String sizeValue = forceShrink ? String.valueOf(size) : String.valueOf(borderService().getNextBorder());
        String timeValue = TimeFormatUtils.formatTimeUnit(seconds);

        Utilities.broadcast(
                Message.BORDER_SHRINKING_TIME.replace("<size>", sizeValue).replace("<time>", timeValue));
    }
}
