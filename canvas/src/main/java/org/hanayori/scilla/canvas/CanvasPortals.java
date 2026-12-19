package org.hanayori.scilla.canvas;

import org.bukkit.Axis;
import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.data.Orientable;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;
import org.bukkit.plugin.Plugin;

import java.util.Optional;
import java.util.function.Consumer;
import java.util.logging.Level;

/**
 * Finds or builds the exit portal at an exact location, like Paper does after a {@code PlayerPortalEvent#setTo}. Follows
 * Canvas's own {@code Entity#portalToAsync}, which always scales 1:8, through server code the API does not expose.
 */
final class CanvasPortals {

    /** Extra blocks to load, so that looking at a portal's frame never leaves the loaded chunks. */
    private static final int BUFFER = 32;

    private final Plugin plugin;

    CanvasPortals(Plugin plugin) {
        this.plugin = plugin;
    }

    void teleport(Player player, Location target) {
        Location from = player.getLocation();
        Axis axis = from.getBlock().getBlockData() instanceof Orientable portal ? portal.getAxis() : Axis.X;
        // Standing in the portal would retry every tick while the chunks load.
        player.setPortalCooldown(200);

        try {
            Search search = new Search(player, target);
            // Empty chunks are enough for the portal index; only building a new portal needs generated ones.
            search.load(search.searchRadius, "EMPTY", () -> {
                Object found = search.find();
                if (found != null) {
                    arrive(player, from, axis, search.exit(found));
                    return;
                }
                search.load(search.createRadius, "FULL", () -> {
                    // Someone else may have built one nearby while the chunks were loading.
                    Object portal = search.find();
                    if (portal == null) portal = search.create(axis);
                    arrive(player, from, axis, portal == null ? target : search.exit(portal));
                });
            });
        } catch (ReflectiveOperationException e) {
            fail(player, target, e);
        }
    }

    private void arrive(Player player, Location from, Axis axis, Location exit) {
        boolean turned = exit.getBlock().getBlockData() instanceof Orientable portal && portal.getAxis() != axis;
        exit.setYaw(from.getYaw() + (turned ? 90 : 0));
        exit.setPitch(from.getPitch());
        player.teleportAsync(exit, TeleportCause.NETHER_PORTAL).thenAccept(success -> {
            if (success) player.playEffect(exit, Effect.PORTAL_TRAVEL, null);
        });
    }

    private void fail(Player player, Location target, Exception e) {
        plugin.getLogger().log(Level.SEVERE, "Could not find or create the exit portal", e);
        player.teleportAsync(target, TeleportCause.NETHER_PORTAL);
    }

    @FunctionalInterface
    private interface Step {
        void run() throws ReflectiveOperationException;
    }

    private final class Search {

        private final Player player;
        private final Location target;
        private final Object level;
        private final Object border;
        private final Object pos;
        private final int searchRadius;
        private final int createRadius;

        Search(Player player, Location target) throws ReflectiveOperationException {
            this.player = player;
            this.target = target;
            World world = target.getWorld();
            level = world.getClass().getMethod("getHandle").invoke(world);
            border = level.getClass().getMethod("getWorldBorder").invoke(level);
            pos = border.getClass()
                    .getMethod("clampToBounds", double.class, double.class, double.class)
                    .invoke(border, target.getX(), target.getY(), target.getZ());

            Object config = level.getClass().getMethod("paperConfig").invoke(level);
            Object environment = config.getClass().getField("environment").get(config);
            int radius = environment.getClass().getField("portalSearchRadius").getInt(environment);
            boolean scaled = environment.getClass().getField("portalSearchVanillaDimensionScaling").getBoolean(environment);
            searchRadius = scaled && world.getEnvironment() == World.Environment.NETHER
                    ? (int) (radius / world.getCoordinateScale())
                    : radius;
            createRadius = environment.getClass().getField("portalCreateRadius").getInt(environment);
        }

        /** Runs the step on the thread that owns the chunks, while they are guaranteed to be loaded. */
        void load(int radius, String status, Step step) throws ReflectiveOperationException {
            Class<?> statusClass = Class.forName("net.minecraft.world.level.chunk.status.ChunkStatus");
            Class<?> priority = Class.forName("ca.spottedleaf.concurrentutil.util.Priority");
            Consumer<Object> loaded = chunks -> {
                try {
                    step.run();
                } catch (ReflectiveOperationException e) {
                    fail(player, target, e);
                }
            };
            level.getClass()
                    .getMethod("moonrise$loadChunksAsync", pos.getClass(), int.class, statusClass, priority, Consumer.class)
                    .invoke(level, pos, radius + BUFFER, statusClass.getField(status).get(null),
                            priority.getField("HIGH").get(null), loaded);
        }

        Object find() throws ReflectiveOperationException {
            return Class.forName("net.minecraft.world.level.block.NetherPortalBlock")
                    .getMethod("findPortalAround", level.getClass(), pos.getClass(), border.getClass(), int.class)
                    .invoke(null, level, pos, border, searchRadius);
        }

        Object create(Axis axis) throws ReflectiveOperationException {
            Class<?> axisClass = Class.forName("net.minecraft.core.Direction$Axis");
            Object forcer = level.getClass().getMethod("getPortalForcer").invoke(level);
            return ((Optional<?>) forcer.getClass()
                            .getMethod("createPortal", pos.getClass(), axisClass,
                                    Class.forName("net.minecraft.world.entity.Entity"), int.class)
                            .invoke(forcer, pos, axisClass.getField(axis.name()).get(null), null, createRadius))
                    .orElse(null);
        }

        /** Middle of the opening, which is usually two blocks wide along the portal's own axis. */
        Location exit(Object portal) throws ReflectiveOperationException {
            Object corner = portal.getClass().getField("minCorner").get(portal);
            Location exit = new Location(
                    target.getWorld(),
                    (int) corner.getClass().getMethod("getX").invoke(corner),
                    (int) corner.getClass().getMethod("getY").invoke(corner),
                    (int) corner.getClass().getMethod("getZ").invoke(corner));
            boolean alongZ = exit.getBlock().getBlockData() instanceof Orientable data && data.getAxis() == Axis.Z;
            int width = portal.getClass().getField("axis1Size").getInt(portal);
            return exit.add(alongZ ? 0.5 : width / 2.0, 0, alongZ ? width / 2.0 : 0.5);
        }
    }
}
