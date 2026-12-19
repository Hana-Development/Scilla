package org.hanayori.scilla.task;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import lombok.Getter;
import lombok.Setter;
import org.hanayori.aster.schedule.Schedulers;

import java.util.List;

public abstract class AbstractScheduleTask {

    protected volatile ScheduledTask task;
    protected List<Integer> importanceSeconds =
            List.of(1800, 1200, 900, 600, 300, 240, 180, 120, 60, 30, 20, 10, 9, 8, 7, 6, 5, 4, 3, 2, 1);

    @Getter
    @Setter
    private volatile int seconds;

    public void run(boolean async, long interval) {
        onStart();
        task = async
                ? Schedulers.getAsyncScheduler().runTimer(tick(), 20L, interval)
                : Schedulers.getGlobalScheduler().runTimer(tick(), 20L, interval);
    }

    public abstract Runnable tick();

    public void cancel() {
        if (task != null) {
            task.cancel();
        }
        onCancel();
    }

    public void remove() {
        if (task != null) {
            task.cancel();
        }
    }

    public void onStart() {}

    public void onCancel() {}

    public boolean isImportanceSeconds(int seconds) {
        return importanceSeconds.contains(seconds);
    }

    public void decrementSeconds() {
        this.seconds--;
    }

    public void incrementSeconds() {
        this.seconds++;
    }
}
