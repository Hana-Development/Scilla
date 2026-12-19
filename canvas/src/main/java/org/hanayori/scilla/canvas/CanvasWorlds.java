package org.hanayori.scilla.canvas;

import org.bukkit.Bukkit;
import org.bukkit.World;

import java.util.concurrent.CompletableFuture;

public final class CanvasWorlds {

    private CanvasWorlds() {}

    /** Must be called on the global region. Completes with whether the world was unloaded, on an arbitrary thread. */
    public static CompletableFuture<Boolean> unload(World world) {
        CompletableFuture<Boolean> future = new CompletableFuture<>();
        Bukkit.getServer().unloadWorldAsync(world, false, result -> future.complete(result.isSuccess()));
        return future;
    }
}
