package org.hanayori.scilla.manager;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Bukkit;
import org.bukkit.Difficulty;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.WorldType;
import org.bukkit.entity.Animals;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.hanayori.aster.component.DependsOn;
import org.hanayori.aster.component.PostInit;
import org.hanayori.aster.component.Service;
import org.hanayori.aster.schedule.Schedulers;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.game.registry.GameRegistry;
import org.hanayori.scilla.config.ConfigService;
import org.hanayori.scilla.config.impl.MainConfig;
import org.hanayori.scilla.config.impl.WorldConfig;
import org.hanayori.scilla.hook.PluginHookService;
import org.hanayori.scilla.manager.world.ScillaBiomeProvider;
import org.hanayori.scilla.manager.world.ScillaChunkGenerator;
import org.hanayori.scilla.utils.LocationEx;
import org.hanayori.scilla.utils.Utilities;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Stream;

@DependsOn(ConfigService.class)
@Service
@RequiredArgsConstructor
@Slf4j
public class WorldService {

    private final GameService gameService;
    private final PluginHookService pluginHookService;
    private final MainConfig mainConfig;
    private final WorldConfig worldConfig;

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
        WorldCreator creator = new WorldCreator(worldName).environment(environment).type(worldType);
        applyGenerator(creator, environment);
        World world = Bukkit.createWorld(creator);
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

    private WorldConfig.WorldGeneratorConfig getGeneratorConfig(World.Environment environment) {
        return environment == World.Environment.NORMAL ? worldConfig.getOverworld() : null;
    }

    private void applyGenerator(WorldCreator creator, World.Environment environment) {
        WorldConfig.WorldGeneratorConfig generatorConfig = getGeneratorConfig(environment);
        if (generatorConfig == null || !generatorConfig.isEnabled()) {
            return;
        }

        ScillaBiomeProvider biomeProvider = ScillaBiomeProvider.fromConfig(generatorConfig);
        if (biomeProvider != null) {
            creator.biomeProvider(biomeProvider);
        }

        ScillaChunkGenerator chunkGenerator =
                ScillaChunkGenerator.fromConfig(environment, generatorConfig, biomeProvider);
        if (chunkGenerator != null) {
            creator.generator(chunkGenerator);
        }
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

    public boolean unloadWorld(World world) {
        if (world == null) {
            return true;
        }
        return Bukkit.unloadWorld(world, false);
    }

    public void deleteWorld(String worldName) {
        Utilities.broadcast("<white>Started deleting the world <#74D2ED>" + worldName + "<white>...");
        deleteWorldSilently(worldName);
        Utilities.broadcast("<white>Finished deleting the world <#74D2ED>" + worldName + "<white>!");
    }

    private void deleteWorldSilently(String worldName) {
        Set<Path> targetPaths = collectWorldPaths(worldName);

        World world = Bukkit.getWorld(worldName);
        if (world != null) {
            targetPaths.add(world.getWorldPath().toAbsolutePath().normalize());
            evacuatePlayers(world);
            if (!unloadWorld(world)) {
                log.warn(
                        "Failed to unload world '{}'. Remaining players: {}",
                        world.getName(),
                        world.getPlayers().size());
            }
        }

        for (Path path : targetPaths) {
            if (Files.exists(path)) {
                deleteDirectory(path);
            }
        }
    }

    private Set<Path> collectWorldPaths(String worldName) {
        Set<Path> targetPaths = new LinkedHashSet<>();
        Path dimensionPath = resolveDimensionPath(getLevelDirectoryOrNull(), worldName);
        if (dimensionPath != null) {
            targetPaths.add(dimensionPath.toAbsolutePath().normalize());
        }
        targetPaths.add(Bukkit.getWorldContainer().toPath().resolve(worldName).toAbsolutePath().normalize());
        return targetPaths;
    }

    public void regenerateWorlds() {
        GameRegistry registry = gameService.getRegistry();

        mainConfig.getWorld().setLoaded(false);
        mainConfig.getWorld().setPlayed(true);
        mainConfig.save();

        deleteWorld(registry.getUhcWorld());
        deleteWorld(registry.getNetherWorld());

        createWorld(registry.getUhcWorld(), World.Environment.NORMAL, WorldType.NORMAL);
        createWorld(registry.getNetherWorld(), World.Environment.NETHER, WorldType.NORMAL);

        int borderSize = gameService.getGame().getSetting().getBorderSize();
        int configSize = mainConfig.getPreGenerateWorldSize();
        loadWorld(registry.getUhcWorld(), configSize == -1 ? borderSize : configSize);
    }

    public void clearEntities(World world) {
        Schedulers.getGlobalScheduler()
                .run(() -> world.getEntitiesByClasses(Monster.class, Animals.class, Villager.class)
                        .forEach(Entity::remove));
    }

    static Path resolveDimensionPath(Path levelDirectory, String worldName) {
        if (levelDirectory == null || worldName == null || worldName.isBlank()) {
            return null;
        }
        String normalizedKey = worldName.toLowerCase(Locale.ENGLISH).replace(" ", "_");
        return levelDirectory.resolve("dimensions").resolve("minecraft").resolve(normalizedKey);
    }

    private Path getLevelDirectoryOrNull() {
        try {
            return Bukkit.getServer().getLevelDirectory();
        } catch (NoSuchMethodError ignored) {
            return null;
        }
    }

    private void evacuatePlayers(World world) {
        if (world.getPlayers().isEmpty()) {
            return;
        }
        Location fallback = LocationEx.LOBBY.getLocation();
        if (fallback == null || fallback.getWorld() == null || fallback.getWorld().equals(world)) {
            World defaultWorld = Bukkit.getWorlds().stream()
                    .filter(candidate -> !candidate.equals(world))
                    .filter(candidate -> candidate.getEnvironment() == World.Environment.NORMAL)
                    .findFirst()
                    .orElse(null);
            if (defaultWorld == null) {
                return;
            }
            fallback = defaultWorld.getSpawnLocation();
        }
        for (Player player : world.getPlayers()) {
            player.teleport(fallback);
        }
    }

    private void deleteDirectory(Path root) {
        try (Stream<Path> walk = Files.walk(root)) {
            for (Path entry : walk.sorted(Comparator.reverseOrder()).toList()) {
                try {
                    Files.deleteIfExists(entry);
                } catch (IOException e) {
                    log.error("Failed to delete {}: {}", entry, e.getMessage());
                }
            }
        } catch (IOException e) {
            log.error("Failed to traverse directory {}: {}", root, e.getMessage());
        }
    }
}
