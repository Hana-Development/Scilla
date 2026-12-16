package org.hanayori.scilla.utils.cooldown;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.hanayori.aster.schedule.Schedulers;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public class Cooldown<T> {

    private final long defaultCooldown;
    private @Nullable Consumer<T> removalListener;
    private final Map<T, Long> expirations = new ConcurrentHashMap<>();
    private final Map<T, ScheduledTask> tasks = new ConcurrentHashMap<>();

    public Cooldown(long defaultCooldown) {
        this(defaultCooldown, null);
    }

    public Cooldown(long defaultCooldown, @Nullable Consumer<T> removalListener) {
        this.defaultCooldown = defaultCooldown;
        this.removalListener = removalListener;
    }

    public void removalListener(@Nullable Consumer<T> removalListener) {
        this.removalListener = removalListener;
    }

    public void addCooldown(T key) {
        addCooldown(key, defaultCooldown);
    }

    public void addCooldown(T key, long durationMillis) {
        long expireAt = System.currentTimeMillis() + durationMillis;
        expirations.put(key, expireAt);

        ScheduledTask previous = tasks.remove(key);
        if (previous != null) {
            previous.cancel();
        }

        if (removalListener != null) {
            long delayTicks = Math.max(1L, (durationMillis + 49L) / 50L);
            ScheduledTask task = Schedulers.getGlobalScheduler().runLater(() -> {
                Long current = expirations.get(key);
                if (current != null && current <= System.currentTimeMillis()) {
                    expirations.remove(key, current);
                    tasks.remove(key);
                    removalListener.accept(key);
                }
            }, delayTicks);
            if (task != null) {
                tasks.put(key, task);
            }
        }
    }

    public void removeCooldown(T key) {
        expirations.remove(key);
        ScheduledTask task = tasks.remove(key);
        if (task != null) {
            task.cancel();
        }
    }

    public boolean isCooldown(T key) {
        return getCooldown(key) > 0L;
    }

    public long getCooldown(T key) {
        Long expireAt = expirations.get(key);
        if (expireAt == null) {
            return 0L;
        }
        long remaining = expireAt - System.currentTimeMillis();
        if (remaining <= 0L) {
            expirations.remove(key, expireAt);
            return 0L;
        }
        return remaining;
    }

    public String formatSeconds(long millis) {
        return String.format(Locale.US, "%.1f", Math.max(0L, millis) / 1000.0);
    }

    public void clear() {
        expirations.clear();
        tasks.values().forEach(ScheduledTask::cancel);
        tasks.clear();
    }
}
