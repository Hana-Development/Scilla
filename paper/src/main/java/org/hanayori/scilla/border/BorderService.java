package org.hanayori.scilla.border;

import com.destroystokyo.paper.event.entity.PreCreatureSpawnEvent;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.World;
import org.bukkit.WorldBorder;
import org.bukkit.block.Block;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.hanayori.aster.component.PostDestroy;
import org.hanayori.aster.component.PostInit;
import org.hanayori.aster.component.Service;
import org.hanayori.aster.schedule.Schedulers;
import org.hanayori.scilla.api.event.ScillaBorderShrunkEvent;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.game.GameState;
import org.hanayori.scilla.game.registry.CombatLogger;
import org.hanayori.scilla.game.registry.GameRegistry;
import org.hanayori.scilla.scenario.ScenarioService;
import org.hanayori.scilla.team.Team;
import org.hanayori.scilla.team.TeamService;
import org.hanayori.scilla.config.impl.MainConfig;
import org.hanayori.scilla.world.WorldService;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.UHCUtils;
import org.hanayori.scilla.utils.Utilities;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Queue;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

@Getter
@Service
@RequiredArgsConstructor
@Slf4j
public class BorderService implements Listener {

    static final double WORLD_BORDER_CENTER = 0.5;
    static final double WORLD_BORDER_PIXEL_OFFSET = 1.0 / 16.0;

    /** Half the width of a player or combat logger, in blocks. */
    private static final double HALF_BODY_WIDTH = 0.3;

    /** How far from their scatter location players may move, in blocks, until the game starts. */
    private static final double SCATTER_BORDER_RADIUS = 5.0;

    private static final int MAX_CONCURRENT_CHUNK_LOADS = 8;
    private static final long MAX_TICK_TIME_NANOS = 2_000_000L;

    private final Set<ScheduledTask> activeBorderTasks = ConcurrentHashMap.newKeySet();
    private final Map<String, Integer> worldBorderRadii = new ConcurrentHashMap<>();

    private final GameService gameService;
    private final TeamService teamService;
    private final WorldService worldService;
    private final ScenarioService scenarioService;
    private final MainConfig mainConfig;

    private int randomTeleport;
    private int borderHeight;
    private int borderInterval;
    private int[] allowedBorderSizes;

    @Setter
    private boolean glassBorderEnabled;

    @Setter
    private Material visualBorderBlock;

    @Setter
    private boolean bedrockBorderEnabled;

    @Setter
    private Material borderBlock;

    private boolean worldBorderEnabled;
    private double worldBorderDamage;
    private double worldBorderDamageBuffer;

    @PostInit
    public void onPostInit() {
        MainConfig.Border border = mainConfig.getBorder();
        this.randomTeleport = border.getRandomTeleport();
        this.borderInterval = border.getInterval();
        this.allowedBorderSizes =
                border.getAllowedSize().stream().mapToInt(i -> i).toArray();

        MainConfig.Border.BedrockBorder bedrock = border.getBedrockBorder();
        this.bedrockBorderEnabled = bedrock.isEnabled();
        this.borderBlock = bedrock.getBlock();
        this.borderHeight = bedrock.getHeight();

        MainConfig.Border.GlassBorder glass = border.getGlassBorder();
        this.glassBorderEnabled = glass.isEnabled() && glass.getBlock() != Material.AIR;
        this.visualBorderBlock = glass.getBlock();

        MainConfig.Border.VisualBorder visual = border.getVisualBorder();
        this.worldBorderEnabled = visual.isEnabled();
        this.worldBorderDamage = visual.getDamage();
        this.worldBorderDamageBuffer = visual.getDamageBuffer();
    }

    @PostDestroy
    public void onPostDestroy() {
        cancelActiveBorderTasks();

        MainConfig.Border border = mainConfig.getBorder();

        MainConfig.Border.BedrockBorder bedrock = border.getBedrockBorder();
        bedrock.setEnabled(this.bedrockBorderEnabled);
        bedrock.setBlock(this.borderBlock);
        bedrock.setHeight(this.borderHeight);

        MainConfig.Border.GlassBorder glass = border.getGlassBorder();
        glass.setEnabled(this.glassBorderEnabled);
        glass.setBlock(this.visualBorderBlock);

        MainConfig.Border.VisualBorder visual = border.getVisualBorder();
        visual.setEnabled(this.worldBorderEnabled);
        visual.setDamage(this.worldBorderDamage);
        visual.setDamageBuffer(this.worldBorderDamageBuffer);

        mainConfig.save();
    }

    public void setBorderHeight(int height) {
        this.borderHeight = Math.max(1, height);
    }

    public void setWorldBorderEnabled(boolean enabled) {
        this.worldBorderEnabled = enabled;
        refreshWorldBorders();
    }

    public void setWorldBorderDamage(double damage) {
        this.worldBorderDamage = Math.max(0.0, Math.round(damage * 10.0) / 10.0);
        refreshWorldBorders();
    }

    public void setWorldBorderDamageBuffer(double buffer) {
        this.worldBorderDamageBuffer = Math.max(0.0, Math.round(buffer * 10.0) / 10.0);
        refreshWorldBorders();
    }

    private void refreshWorldBorders() {
        GameRegistry registry = gameService.getRegistry();
        GameState state = registry.getState();
        if (state != GameState.INGAME && state != GameState.ENDING) {
            worldBorderRadii.clear();
            syncAllPlayerWorldBorders();
            return;
        }
        int borderSize = gameService.getGame().getSetting().getBorderSize();
        setWorldBorder(registry.getUhcWorld(), borderSize);
        if (gameService.getGame().getSetting().isNether()) {
            setWorldBorder(registry.getNetherWorld(), borderSize / worldService.getNetherScale());
        } else {
            worldBorderRadii.remove(registry.getNetherWorld());
        }
        syncAllPlayerWorldBorders();
    }

    public void handleStartSeconds(int size) {
        GameRegistry registry = gameService.getRegistry();

        Utilities.broadcast(Message.BORDER_SHRUNK.replace("<size>", String.valueOf(size)));

        World uhcWorld = Bukkit.getWorld(registry.getUhcWorld());
        if (uhcWorld != null) {
            shrinkBorder(uhcWorld, size);
        }

        if (gameService.getGame().getSetting().isNether()) {
            World netherWorld = Bukkit.getWorld(registry.getNetherWorld());
            if (netherWorld != null) {
                shrinkBorder(netherWorld, size / 2);
            }
        }
    }

    public int getNextBorder() {
        int currentBorder = gameService.getGame().getSetting().getBorderSize();

        for (int i = 0; i < allowedBorderSizes.length; i++) {
            if (allowedBorderSizes[i] == currentBorder) {
                return i > 0 ? allowedBorderSizes[i - 1] : currentBorder;
            }
        }

        return allowedBorderSizes[0];
    }

    private void shrinkBorder(World world, int size) {
        String worldName = world.getName();
        int netherBorderSize = 500;

        Schedulers.getGlobalScheduler().run(() -> {
            if (world.getEnvironment() != World.Environment.NORMAL) return;

            gameService.getGame().getSetting().setBorderSize(size);
            Schedulers.getGlobalScheduler().runLater(() -> setWorldBorder(worldName, size), 20L);
            Bukkit.getPluginManager().callEvent(new ScillaBorderShrunkEvent(size, world));

            if (size == netherBorderSize) {
                World nether = Bukkit.getWorld(gameService.getRegistry().getNetherWorld());
                if (nether != null) {
                    ThreadLocalRandom random = ThreadLocalRandom.current();
                    List<CompletableFuture<?>> teleports = new ArrayList<>();
                    for (Player player : nether.getPlayers()) {
                        teleports.add(gameService.teleportToRandomLocation(player, netherBorderSize));
                    }
                    for (CombatLogger logger : gameService.getRegistry().getCombatLoggers().values()) {
                        LivingEntity entity = logger.getSpawnedEntity();
                        if (entity != null && entity.getWorld().equals(nether)) {
                            teleports.add(teleportAboveGround(
                                    entity, world, random.nextInt(-size, size), random.nextInt(-size, size)));
                        }
                    }
                    // Unload on a scheduler tick: worlds cannot be unloaded from a mid-tick chunk callback.
                    CompletableFuture.allOf(teleports.toArray(CompletableFuture[]::new))
                            .thenRun(() -> Schedulers.getGlobalScheduler()
                                    .run(() -> worldService.unloadWorld(nether).thenAccept(unloaded -> {
                                        if (!unloaded) {
                                            log.warn("Failed to unload the nether after the border closed it.");
                                        }
                                    })));
                }
            } else if (size == 100 && !scenarioService.isEnabled("Permanight")) {
                world.setTime(1000);
                Utilities.setGameRule(world, "advance_time", false);
                Utilities.broadcast(Message.BORDER_PERMANENT_DAY);
            } else if (size == allowedBorderSizes[0]
                    && gameService.getGame().getSetting().isLastBorderFlat()) {
                gameService.getRegistry().setCanShrink(false);
                flattenLastBorder(world, size);
                return;
            }

            shrinkBorder(worldName, size, getBorderHeight());
            checkBorder(size, world, size <= randomTeleport);
        });
    }

    private void flattenLastBorder(World world, int size) {
        world.getChunksAtAsync(-size >> 4, -size >> 4, size >> 4, size >> 4, false,
                () -> Schedulers.getGlobalScheduler().run(() -> createFlatGround(world, size)
                        .whenComplete((ignored, throwable) -> {
                            if (throwable != null) {
                                log.error("Failed to flatten the last border", throwable);
                            }
                            Schedulers.getGlobalScheduler().execute(() -> finishFlattening(world, size));
                        })));
    }

    private void finishFlattening(World world, int size) {
        gameService.getRegistry().getAlivePlayers().stream()
                .map(Bukkit::getPlayer)
                .filter(Objects::nonNull)
                .forEach(player -> Schedulers.getEntityScheduler(player).execute(() -> {
                    Location target = player.getLocation();
                    if (target.getBlockY() < 60 || !isInBorder(player, size)) return;

                    target.setY(player.getWorld().getHighestBlockYAt(target.getBlockX(), target.getBlockZ()) + 1);
                    player.teleportAsync(target);
                }));

        // After the ground: flattening clears the border columns too, so it would erase the wall.
        shrinkBorder(world.getName(), size, getBorderHeight());
        checkBorder(size, world, size <= randomTeleport);
    }

    public void setWorldBorder(String worldName, int radius) {
        if (!isGameWorld(worldName)) {
            return;
        }
        worldBorderRadii.put(worldName, radius);
        World world = Bukkit.getWorld(worldName);
        if (world != null) {
            for (Player player : world.getPlayers()) {
                syncWorldBorder(player);
            }
        }
    }

    public void syncWorldBorder(Player player) {
        if (player == null || !player.isOnline()) {
            return;
        }
        Schedulers.getEntityScheduler(player).execute(() -> applyWorldBorder(player));
    }

    private void applyWorldBorder(Player player) {
        World world = player.getWorld();
        GameRegistry registry = gameService.getRegistry();
        if (registry.getState() == GameState.SCATTERING && world.getName().equals(registry.getUhcWorld())) {
            Team team = UHCUtils.getTeam(player);
            if (team != null && team.getScatterLocation() != null) {
                player.setWorldBorder(createScatterBorder(team.getScatterLocation()));
                return;
            }
        }
        Integer radius = resolveWorldBorderRadius(world.getName());
        if (radius == null) {
            player.setWorldBorder(null);
            return;
        }
        player.setWorldBorder(createVirtualWorldBorder(radius));
    }

    private void syncAllPlayerWorldBorders() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            syncWorldBorder(player);
        }
    }

    private WorldBorder createScatterBorder(Location center) {
        WorldBorder border = Bukkit.createWorldBorder();
        border.setCenter(center.getX(), center.getZ());
        border.setSize(SCATTER_BORDER_RADIUS * 2.0);
        border.setDamageAmount(0.0);
        // The default warning distance would tint the whole screen red inside a border this small.
        border.setWarningDistance(0);
        return border;
    }

    private WorldBorder createVirtualWorldBorder(int radius) {
        WorldBorder border = Bukkit.createWorldBorder();
        border.setCenter(WORLD_BORDER_CENTER, WORLD_BORDER_CENTER);
        border.setSize(calculateWorldBorderSize(radius));
        border.setDamageAmount(worldBorderDamage);
        border.setDamageBuffer(worldBorderDamageBuffer);
        return border;
    }

    private Integer resolveWorldBorderRadius(String worldName) {
        GameRegistry registry = gameService.getRegistry();
        return resolveWorldBorderRadius(
                worldBorderEnabled,
                worldName,
                registry.getUhcWorld(),
                registry.getNetherWorld(),
                gameService.getGame().getSetting().isNether(),
                worldBorderRadii);
    }

    static Integer resolveWorldBorderRadius(
            boolean enabled,
            String worldName,
            String uhcWorld,
            String netherWorld,
            boolean netherEnabled,
            Map<String, Integer> radii) {
        if (!enabled || !isGameWorld(worldName, uhcWorld, netherWorld, netherEnabled)) {
            return null;
        }
        return radii.get(worldName);
    }

    private boolean isGameWorld(String worldName) {
        GameRegistry registry = gameService.getRegistry();
        return isGameWorld(
                worldName,
                registry.getUhcWorld(),
                registry.getNetherWorld(),
                gameService.getGame().getSetting().isNether());
    }

    static boolean isGameWorld(String worldName, String uhcWorld, String netherWorld, boolean netherEnabled) {
        if (worldName == null) {
            return false;
        }
        if (worldName.equals(uhcWorld)) {
            return true;
        }
        return netherEnabled && worldName.equals(netherWorld);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerJoin(PlayerJoinEvent event) {
        syncWorldBorder(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerChangedWorld(PlayerChangedWorldEvent event) {
        syncWorldBorder(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        Schedulers.getGlobalScheduler().runLater(() -> syncWorldBorder(player), 1L);
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onPreCreatureSpawn(PreCreatureSpawnEvent event) {
        if (shouldCancelEntitySpawn(event.getSpawnLocation(), event.getReason())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onCreatureSpawn(CreatureSpawnEvent event) {
        if (shouldCancelEntitySpawn(event.getLocation(), event.getSpawnReason())) {
            event.setCancelled(true);
        }
    }

    private boolean shouldCancelEntitySpawn(Location location, CreatureSpawnEvent.SpawnReason reason) {
        if (location == null || location.getWorld() == null || reason == CreatureSpawnEvent.SpawnReason.CUSTOM) {
            return false;
        }
        GameRegistry registry = gameService.getRegistry();
        if (registry == null || gameService.getGame() == null) {
            return false;
        }
        Integer radius = resolveSpawnBorderRadius(
                registry.getState(),
                location.getWorld().getName(),
                registry.getUhcWorld(),
                registry.getNetherWorld(),
                gameService.getGame().getSetting().isNether(),
                gameService.getGame().getSetting().getBorderSize(),
                worldService.getNetherScale());
        return radius != null && !isWithinBorderBounds(location.getX(), location.getZ(), radius);
    }

    static Integer resolveSpawnBorderRadius(
            GameState state,
            String worldName,
            String uhcWorld,
            String netherWorld,
            boolean netherEnabled,
            int borderSize,
            int netherScale) {
        if (state != GameState.SCATTERING && state != GameState.INGAME && state != GameState.ENDING) {
            return null;
        }
        if (borderSize <= 0 || !isGameWorld(worldName, uhcWorld, netherWorld, netherEnabled)) {
            return null;
        }
        if (worldName.equals(uhcWorld)) {
            return borderSize;
        }
        return Math.max(1, borderSize / Math.max(1, netherScale));
    }

    static boolean isWithinBorderBounds(double x, double z, int radius) {
        double halfSize = calculateWorldBorderSize(radius) / 2.0;
        return Math.abs(x - WORLD_BORDER_CENTER) <= halfSize
                && Math.abs(z - WORLD_BORDER_CENTER) <= halfSize;
    }

    static double calculateWorldBorderSize(int radius) {
        return Math.max(1.0, (radius - 0.5 + WORLD_BORDER_PIXEL_OFFSET) * 2.0);
    }

    private CompletableFuture<Void> createFlatGround(World world, int size) {
        int chunkMin = -size >> 4;
        int chunkMax = size >> 4;

        List<CompletableFuture<Void>> chunks = new ArrayList<>();
        for (int chunkX = chunkMin; chunkX <= chunkMax; chunkX++) {
            for (int chunkZ = chunkMin; chunkZ <= chunkMax; chunkZ++) {
                int x = chunkX;
                int z = chunkZ;
                chunks.add(Schedulers.getChunkScheduler(world, x, z)
                        .execute(() -> flattenChunk(world.getChunkAt(x, z), size)));
            }
        }
        return CompletableFuture.allOf(chunks.toArray(CompletableFuture[]::new));
    }

    private void flattenChunk(Chunk chunk, int size) {
        int minY = 54;
        int maxY = 150;
        Material bedrock = Material.BEDROCK;
        Material grass = Material.GRASS_BLOCK;
        Material air = Material.AIR;

        for (int cx = 0; cx < 16; cx++) {
            int worldX = (chunk.getX() << 4) + cx;
            if (Math.abs(worldX) > size) continue;

            for (int cz = 0; cz < 16; cz++) {
                int worldZ = (chunk.getZ() << 4) + cz;
                if (Math.abs(worldZ) > size) continue;

                for (int y = minY; y <= maxY; y++) {
                    Block block = chunk.getBlock(cx, y, cz);
                    if (y == minY) {
                        block.setType(bedrock);
                    } else if (y == minY + 1) {
                        block.setType(grass);
                    } else {
                        block.setType(air);
                    }
                }
            }
        }
    }

    private void checkBorder(int size, World world, boolean randomTeleportEnabled) {
        int minCoord = -size + 5;
        int maxCoord = size - 5;

        if (randomTeleportEnabled) {
            for (Team team : teamService.getTeams().values()) {
                // Team members are teleported to the same spot, wherever each of them was.
                int x = ThreadLocalRandom.current().nextInt(minCoord, maxCoord);
                int z = ThreadLocalRandom.current().nextInt(minCoord, maxCoord);
                for (UUID uuid : team.getMembers(true)) {
                    LivingEntity entity = getLivingEntity(uuid);
                    if (entity == null) continue;

                    Schedulers.getEntityScheduler(entity).execute(() -> {
                        if (!isInBorder(entity, size) || (entity.getLocation().getBlockY() < 55 && size < 100)) {
                            teleportAboveGround(entity, world, x, z);
                        }
                    });
                }
            }
        } else {
            gameService.getRegistry().getAlivePlayers().stream()
                    .map(this::getLivingEntity)
                    .filter(Objects::nonNull)
                    .forEach(entity -> Schedulers.getEntityScheduler(entity).execute(() -> {
                        if (isInBorder(entity, size)) return;

                        Location loc = entity.getLocation();
                        int x = Math.clamp(loc.getBlockX(), -size + 3, size - 3);
                        int z = Math.clamp(loc.getBlockZ(), -size + 3, size - 3);
                        teleportAboveGround(entity, entity.getWorld(), x, z);
                    }));
        }
    }

    private LivingEntity getLivingEntity(UUID uuid) {
        Player player = Bukkit.getPlayer(uuid);
        if (player != null) {
            return player;
        }

        return gameService.findCombatLogger(uuid).map(CombatLogger::getSpawnedEntity).orElse(null);
    }

    private CompletableFuture<Void> teleportAboveGround(LivingEntity entity, World world, int x, int z) {
        return Utilities.highestBlockY(world, x, z)
                .thenCompose(y -> {
                    // Centred, or a steep slope in the next column would suffocate them.
                    Location target = new Location(world, x + 0.5, y + 2, z + 0.5);
                    if (!(entity instanceof Player)) {
                        CombatLogger.keepLoaded(target);
                    }
                    return entity.teleportAsync(target);
                })
                .thenRun(() -> Schedulers.getEntityScheduler(entity).execute(() -> entity.setFallDistance(0)))
                .exceptionally(throwable -> {
                    log.error("Failed to move an entity inside the border at {}, {}", x, z, throwable);
                    return null;
                });
    }

    public void shrinkBorder(String worldName, int radius, int blocksHigh) {
        if (!bedrockBorderEnabled || blocksHigh <= 0 || radius < 0) return;

        World world = Bukkit.getWorld(worldName);
        if (world == null) return;

        Material wallMaterial = borderBlock != null ? borderBlock : Material.BEDROCK;
        Deque<ChunkColumnBatch> pendingChunks = new ArrayDeque<>(groupPerimeterColumnsByChunk(radius));
        if (pendingChunks.isEmpty()) return;

        Queue<ReadyChunkBatch> readyChunks = new ConcurrentLinkedQueue<>();
        AtomicInteger inFlightLoads = new AtomicInteger(0);
        AtomicBoolean cancelled = new AtomicBoolean(false);
        AtomicReference<ScheduledTask> taskRef = new AtomicReference<>();

        ScheduledTask task = Schedulers.getGlobalScheduler()
                .runTimer(
                        () -> {
                            if (cancelled.get() || Bukkit.getWorld(worldName) != world) {
                                finishBorderTask(taskRef, cancelled);
                                return;
                            }

                            while (!pendingChunks.isEmpty()
                                    && inFlightLoads.get() + readyChunks.size() < MAX_CONCURRENT_CHUNK_LOADS) {
                                ChunkColumnBatch batch = pendingChunks.poll();
                                if (batch == null) break;

                                inFlightLoads.incrementAndGet();
                                world.getChunkAtAsync(batch.chunkX(), batch.chunkZ())
                                        .whenComplete((chunk, throwable) -> {
                                            if (!cancelled.get() && chunk != null && throwable == null) {
                                                readyChunks.add(new ReadyChunkBatch(chunk, batch.columns()));
                                            }
                                            inFlightLoads.decrementAndGet();
                                        });
                            }

                            long deadline = System.nanoTime() + MAX_TICK_TIME_NANOS;
                            ReadyChunkBatch ready;
                            while ((ready = readyChunks.poll()) != null) {
                                ReadyChunkBatch batch = ready;
                                Schedulers.getChunkScheduler(world, batch.chunk().getX(), batch.chunk().getZ())
                                        .execute(() -> buildChunkBorderColumns(
                                                world, batch.chunk(), batch.columns(), blocksHigh, wallMaterial));
                                if (System.nanoTime() >= deadline) {
                                    break;
                                }
                            }

                            if (pendingChunks.isEmpty() && inFlightLoads.get() == 0 && readyChunks.isEmpty()) {
                                finishBorderTask(taskRef, cancelled);
                            }
                        },
                        1L,
                        1L);

        taskRef.set(task);
        activeBorderTasks.add(task);
    }

    private void finishBorderTask(AtomicReference<ScheduledTask> taskRef, AtomicBoolean cancelled) {
        cancelled.set(true);
        ScheduledTask task = taskRef.get();
        if (task != null) {
            task.cancel();
            activeBorderTasks.remove(task);
        }
    }

    private void cancelActiveBorderTasks() {
        for (ScheduledTask task : activeBorderTasks) {
            task.cancel();
        }
        activeBorderTasks.clear();
    }

    static List<ChunkColumnBatch> groupPerimeterColumnsByChunk(int radius) {
        if (radius < 0) {
            return List.of();
        }

        Map<Long, List<ColumnCoord>> grouped = new LinkedHashMap<>();
        if (radius == 0) {
            addColumnToChunkGroup(grouped, 0, 0);
        } else {
            for (int z = -radius; z <= radius; z++) {
                addColumnToChunkGroup(grouped, -radius, z);
            }
            for (int z = -radius; z <= radius; z++) {
                addColumnToChunkGroup(grouped, radius, z);
            }
            for (int x = -radius + 1; x <= radius - 1; x++) {
                addColumnToChunkGroup(grouped, x, -radius);
            }
            for (int x = -radius + 1; x <= radius - 1; x++) {
                addColumnToChunkGroup(grouped, x, radius);
            }
        }

        List<ChunkColumnBatch> batches = new ArrayList<>(grouped.size());
        for (Map.Entry<Long, List<ColumnCoord>> entry : grouped.entrySet()) {
            long key = entry.getKey();
            int chunkX = (int) (key >> 32);
            int chunkZ = (int) key;
            batches.add(new ChunkColumnBatch(chunkX, chunkZ, entry.getValue()));
        }
        return batches;
    }

    private static void addColumnToChunkGroup(Map<Long, List<ColumnCoord>> grouped, int x, int z) {
        int chunkX = x >> 4;
        int chunkZ = z >> 4;
        long chunkKey = (((long) chunkX) << 32) | (chunkZ & 0xFFFFFFFFL);
        grouped.computeIfAbsent(chunkKey, ignored -> new ArrayList<>(16)).add(new ColumnCoord(x, z));
    }

    private void buildChunkBorderColumns(
            World world, Chunk chunk, List<ColumnCoord> columns, int blocksHigh, Material wallMaterial) {
        int minScanY = world.getMinHeight() + 5;
        int maxBuildY = world.getMaxHeight() - 1;

        for (ColumnCoord column : columns) {
            int localX = column.x() & 15;
            int localZ = column.z() & 15;

            int y = world.getHighestBlockYAt(column.x(), column.z());
            while (y > minScanY && isBlockedWallBlocks(chunk.getBlock(localX, y, localZ).getType())) {
                y--;
            }

            int startY = y + 1;
            int endY = Math.min(startY + blocksHigh - 1, maxBuildY);
            for (int currentY = startY; currentY <= endY; currentY++) {
                chunk.getBlock(localX, currentY, localZ).setType(wallMaterial, false);
            }
        }
    }

    private boolean isBlockedWallBlocks(Material material) {
        return Tag.LEAVES.isTagged(material)
                || Tag.LOGS.isTagged(material)
                || Tag.FLOWERS.isTagged(material)
                || material == Material.AIR
                || material == Material.BROWN_MUSHROOM_BLOCK
                || material == Material.RED_MUSHROOM_BLOCK
                || material == Material.CACTUS
                || material == Material.DEAD_BUSH
                || material == Material.SUGAR_CANE
                || material == Material.ICE
                || material == Material.SNOW;
    }

    private boolean isInBorder(LivingEntity entity, int size) {
        Location loc = entity.getLocation();
        return isInBorder(loc.getX(), loc.getZ(), size);
    }

    /** Whether a body at x, z is clear of the wall, which fills the block columns at -size and size. */
    static boolean isInBorder(double x, double z, int size) {
        double reach = size - 0.5 - HALF_BODY_WIDTH;
        return Math.abs(x - WORLD_BORDER_CENTER) <= reach && Math.abs(z - WORLD_BORDER_CENTER) <= reach;
    }

    record ColumnCoord(int x, int z) {}

    record ChunkColumnBatch(int chunkX, int chunkZ, List<ColumnCoord> columns) {}

    private record ReadyChunkBatch(Chunk chunk, List<ColumnCoord> columns) {}
}
