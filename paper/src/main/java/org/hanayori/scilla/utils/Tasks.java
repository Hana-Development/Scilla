package org.hanayori.scilla.utils;

import lombok.experimental.UtilityClass;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.hanayori.aster.schedule.Scheduler;
import org.hanayori.aster.schedule.Schedulers;

import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

/**
 * Runs work on the thread that owns it. On Paper that is the main thread for everything, so calls from the main thread
 * run immediately; on Canvas every region has its own thread and the work is scheduled when the caller is on another one.
 */
@UtilityClass
public class Tasks {

    public final boolean CANVAS = isCanvas();

    private boolean isCanvas() {
        try {
            Class.forName("io.canvasmc.canvas.WorldUnloadResult");
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    public CompletableFuture<Void> onGlobal(Runnable task) {
        return run(Schedulers.getGlobalScheduler(), task);
    }

    /** The future is cancelled if the entity is removed before the task runs. */
    public CompletableFuture<Void> onEntity(Entity entity, Runnable task) {
        return run(Schedulers.getEntityScheduler(entity), task);
    }

    public CompletableFuture<Void> onChunk(World world, int chunkX, int chunkZ, Runnable task) {
        return run(Schedulers.getChunkScheduler(world, chunkX, chunkZ), task);
    }

    /** Reads something from the entity on its own thread, or the fallback if it is gone or fails. */
    public <T> CompletableFuture<T> read(Entity entity, Supplier<T> reader, T fallback) {
        CompletableFuture<T> future = new CompletableFuture<>();
        onEntity(entity, () -> future.complete(reader.get())).whenComplete((v, t) -> future.complete(fallback));
        return future;
    }

    /**
     * Runs a task that must not run inside the event being handled: on Canvas the entity may not be in any region yet
     * (respawning), or would leave it under the caller's feet (teleporting). Runs immediately on Paper.
     */
    public void afterEvent(Entity entity, Runnable task) {
        if (CANVAS) {
            Schedulers.getEntityScheduler(entity).run(task);
        } else {
            task.run();
        }
    }

    /** {@link Entity#teleport(Location)} on Paper; on Canvas it happens on the entity's next tick. */
    public CompletableFuture<Boolean> teleport(Entity entity, Location location) {
        if (!CANVAS) {
            return CompletableFuture.completedFuture(entity.teleport(location));
        }
        CompletableFuture<Boolean> future = new CompletableFuture<>();
        Location target = location.clone();
        Schedulers.getEntityScheduler(entity)
                .run(() -> entity.teleportAsync(target).whenComplete((success, t) -> future.complete(t == null && success)))
                .exceptionally(t -> {
                    future.complete(false);
                    return null;
                });
        return future;
    }

    /** Loads the chunk and completes on the thread that owns it. */
    public CompletableFuture<Integer> highestBlockY(World world, int x, int z) {
        CompletableFuture<Integer> future = new CompletableFuture<>();
        world.getChunkAtAsync(x >> 4, z >> 4)
                .thenCompose(chunk ->
                        onChunk(world, x >> 4, z >> 4, () -> future.complete(world.getHighestBlockYAt(x, z))))
                .exceptionally(t -> {
                    future.completeExceptionally(t);
                    return null;
                });
        return future;
    }

    private CompletableFuture<Void> run(Scheduler scheduler, Runnable task) {
        if (scheduler.isCurrentThread()) {
            task.run();
            return CompletableFuture.completedFuture(null);
        }
        return scheduler.run(task);
    }
}
