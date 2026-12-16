package org.hanayori.scilla.database;

import lombok.extern.slf4j.Slf4j;
import org.hanayori.aster.component.Service;
import org.hanayori.aster.database.DatabaseManager;
import org.hanayori.aster.database.Repository;
import org.hanayori.aster.database.StorageService;
import org.hanayori.scilla.Scilla;
import org.hanayori.scilla.config.impl.DatabaseConfig;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.function.Supplier;

/**
 * Shared Aster {@link StorageService} and virtual-thread executor for all repositories.
 * Virtual threads are used instead of the Bukkit async scheduler, which rejects tasks
 * during plugin shutdown and would drop final saves.
 */
@Service
@Slf4j
public class ScillaDatabase {

    private final StorageService storage;
    private final Executor executor = Executors.newVirtualThreadPerTaskExecutor();

    public ScillaDatabase(Scilla plugin, DatabaseManager databaseManager, DatabaseConfig config) {
        this.storage = databaseManager.storage(plugin, config.storageCredentials());
        log.info("Connected to {} storage via Aster.", config.getDatabase().getType());
    }

    public <K, T> Repository<K, T> repository(String collection, Class<T> type) {
        return this.storage.repository(collection, type);
    }

    public <T> CompletableFuture<T> async(Supplier<T> query) {
        return CompletableFuture.supplyAsync(query, this.executor);
    }

    public CompletableFuture<Void> async(Runnable query) {
        return CompletableFuture.runAsync(query, this.executor);
    }
}
