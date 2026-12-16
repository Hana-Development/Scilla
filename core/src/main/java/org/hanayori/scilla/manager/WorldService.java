package org.hanayori.scilla.manager;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Bukkit;
import org.bukkit.Difficulty;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.WorldType;
import org.bukkit.entity.Animals;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Villager;
import org.hanayori.aster.component.DependsOn;
import org.hanayori.aster.component.PostInit;
import org.hanayori.aster.component.Service;
import org.hanayori.aster.schedule.Schedulers;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.game.registry.GameRegistry;
import org.hanayori.scilla.config.ConfigService;
import org.hanayori.scilla.config.impl.MainConfig;
import org.hanayori.scilla.hook.PluginHookService;
import org.hanayori.scilla.utils.LocationEx;
import org.hanayori.scilla.utils.Utilities;

import java.io.File;

@DependsOn(ConfigService.class)
@Service
@RequiredArgsConstructor
@Slf4j
public class WorldService {

    private final GameService gameService;
    private final PluginHookService pluginHookService;
    private final MainConfig mainConfig;

    @Getter
    private int netherScale;

    @PostInit
    public void onPostInit() {
        netherScale = mainConfig.getNetherScale();
        setupWorlds();
    }

    public void setupWorlds() {
        GameRegistry registry = gameService.getRegistry();

        if (mainConfig.getWorld().isPlayed()) {
            deleteWorld(registry.getUhcWorld());
            deleteWorld(registry.getNetherWorld());
        }

        createWorld(registry.getUhcWorld(), World.Environment.NORMAL, WorldType.NORMAL);
        createWorld(registry.getNetherWorld(), World.Environment.NETHER, WorldType.NORMAL);

        if (!mainConfig.getWorld().isLoaded()) {
            int borderSize = gameService.getGame().getSetting().getBorderSize();
            int configSize = mainConfig.getPreGenerateWorldSize();
            loadWorld(registry.getUhcWorld(), configSize == -1 ? borderSize : configSize);
        }

        World world = LocationEx.LOBBY.getLocation().getWorld();
        if (world != null) {
            clearEntities(world);
            if (world.getEnvironment() == World.Environment.NORMAL) {
                world.setTime(1000);
                Utilities.setGameRule(world, "advance_time", false);
            }
        }
    }

    public void createWorld(String worldName, World.Environment environment, WorldType worldType) {
        Utilities.broadcast("<white>Started creating the world <#74D2ED>" + worldName + "<white>...");
        World world = Bukkit.createWorld(
                new WorldCreator(worldName).environment(environment).type(worldType));
        if (world == null) {
            log.warn(
                    "Failed to create world '{}' (environment={}). If this is a Nether world, ensure 'allow-nether=true' in server.properties.",
                    worldName,
                    environment);
            return;
        }

        org.hanayori.scilla.utils.Metadata.clearBlocksInWorld(world);
        clearEntities(world);

        world.setDifficulty(Difficulty.EASY);
        Utilities.setGameRule(world, "natural_health_regeneration", false);
        if (environment == World.Environment.NORMAL) {
            world.setTime(0);
            world.setThundering(false);
            Utilities.setGameRule(world, "advance_time", false);
        }

        Utilities.broadcast("<white>Finished creating the world <#74D2ED>" + worldName + "<white>!");
    }

    public void unloadUnusedWorld() {
        unloadWorld(LocationEx.LOBBY.getLocation().getWorld());
        if (!gameService.getGame().getSetting().isNether()) {
            unloadWorld(Bukkit.getWorld(gameService.getRegistry().getNetherWorld()));
        }
    }

    public void loadWorld(String worldName, int worldRadius) {
        World world = Bukkit.getWorld(worldName);
        if (world == null) return;

        clearEntities(world);

        if (pluginHookService.getChunkyHook().fillWorld(worldName, worldRadius)) {
            Utilities.broadcast("<white>Started loading the world <#74D2ED>" + worldName + "<white>...");
        }
    }

    public void unloadWorld(World world) {
        if (world != null) {
            Bukkit.unloadWorld(world, false);
        }
    }

    public void deleteWorld(String worldName) {
        Utilities.broadcast("<white>Started deleting the world <#74D2ED>" + worldName + "<white>...");
        unloadWorld(Bukkit.getWorld(worldName));
        deleteFiles(new File(Bukkit.getWorldContainer(), worldName));
        Utilities.broadcast("<white>Finished deleting the world <#74D2ED>" + worldName + "<white>!");
    }

    public void clearEntities(World world) {
        Schedulers.getGlobalScheduler()
                .run(() -> world.getEntitiesByClasses(Monster.class, Animals.class, Villager.class)
                        .forEach(Entity::remove));
    }

    private void deleteFiles(File path) {
        if (path.exists()) {
            File[] files = path.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isDirectory()) {
                        deleteFiles(file);
                    } else {
                        if (!file.delete()) {
                            log.error("Failed to delete file: {}", file.getAbsolutePath());
                        }
                    }
                }
            }
        }
        if (!path.delete()) {
            log.error("Failed to delete directory: {}", path.getAbsolutePath());
        }
    }
}
