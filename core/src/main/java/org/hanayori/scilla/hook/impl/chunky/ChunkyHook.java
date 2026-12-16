package org.hanayori.scilla.hook.impl.chunky;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Bukkit;
import org.hanayori.aster.schedule.Schedulers;
import org.hanayori.scilla.Scilla;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.config.impl.MainConfig;
import org.hanayori.scilla.hook.PluginHook;
import org.hanayori.scilla.manager.WorldService;
import org.hanayori.scilla.utils.Utilities;
import org.popcraft.chunky.api.ChunkyAPI;

@RequiredArgsConstructor
@Slf4j
public class ChunkyHook implements PluginHook {

    private final GameService gameService;
    private final WorldService worldService;

    private int size;

    @Getter
    private volatile String world;

    @Getter
    private volatile float progress;

    @Getter
    private volatile long chunks;

    @Getter
    private volatile boolean completed = true;

    private ChunkyAPI chunky;

    @Override
    public void register() {
        chunky = Bukkit.getServer().getServicesManager().load(ChunkyAPI.class);

        if (chunky == null) {
            return;
        }

        chunky.onGenerationComplete(event -> {
            String world = normalizeWorldName(event.world());
            String nether = gameService.getRegistry().getNetherWorld();
            Utilities.broadcast("<green>Finished loading the world <dark_green>" + world + "<green>!");
            if (world.equals(gameService.getRegistry().getUhcWorld())) {
                Schedulers.getGlobalScheduler().run(() -> {
                    int scale = Math.max(1, worldService.getNetherScale());
                    int netherSize = Math.max(1, size / scale);
                    if (Bukkit.getWorld(nether) == null || !fillWorld(nether, netherSize)) {
                        log.warn(
                                "Skipping nether pre-generation for '{}' (world not loaded or Chunky task failed to start).",
                                nether);
                        completeLoading();
                    }
                });
            } else if (world.equals(nether)) {
                Schedulers.getGlobalScheduler().run(this::completeLoading);
            }
        });

        chunky.onGenerationProgress(event -> {
            this.world = normalizeWorldName(event.world());
            this.progress = Math.round(event.progress() * 10f) / 10f;
            this.chunks = event.chunks();
        });
        log.info("Hooked 'Chunky' for Chunk Loader support.");
    }

    public boolean fillWorld(String world, int size) {
        if (world.equals(gameService.getRegistry().getUhcWorld())) {
            this.size = size;
        }

        this.world = world;
        this.progress = 0f;
        this.chunks = 0L;
        this.completed = false;

        boolean started = chunky.startTask(world, "square", 0, 0, size, size, "concentric");
        if (!started) {
            log.warn("Failed to start Chunky task for world '{}'.", world);
            this.completed = true;
        }
        return started;
    }

    private void completeLoading() {
        this.completed = true;

        MainConfig config = Scilla.getService(MainConfig.class);
        config.getWorld().setLoaded(true);
        config.getWorld().setPlayed(false);
        config.save();

        Utilities.broadcast("<red>Server rebooting in 5 seconds...");
        Utilities.stop(100L);
    }

    private String normalizeWorldName(String worldName) {
        if (worldName == null) {
            return null;
        }
        int colon = worldName.indexOf(':');
        return colon != -1 ? worldName.substring(colon + 1) : worldName;
    }
}
