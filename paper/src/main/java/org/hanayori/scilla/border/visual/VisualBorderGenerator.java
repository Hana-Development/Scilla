package org.hanayori.scilla.border.visual;

import lombok.RequiredArgsConstructor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.Bukkit;
import org.hanayori.aster.component.Service;
import org.hanayori.aster.movement.MovementListener;
import org.hanayori.scilla.border.BorderService;
import org.hanayori.scilla.border.visual.impl.NetherBorderProvider;
import org.hanayori.scilla.border.visual.impl.OverworldBorderProvider;
import org.jetbrains.annotations.NotNull;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class VisualBorderGenerator implements MovementListener, Listener {

    private static final int RENDER_DISTANCE = 10;
    private static final int VERTICAL_RANGE = 5;

    private final BorderService borderService;
    private final BorderProvider overworldBorderProvider = new OverworldBorderProvider();
    private final BorderProvider netherBorderProvider = new NetherBorderProvider();
    private final Map<UUID, Set<BlockPos>> shownBlocks = new ConcurrentHashMap<>();

    private volatile boolean active;
    private volatile BlockData cachedBlockData;

    public void enable() {
        this.active = true;
    }

    @Override
    public void onMove(@NotNull Player player, @NotNull Location from, @NotNull Location to) {
        if (!active || !borderService.isGlassBorderEnabled()) {
            clearPlayer(player);
            return;
        }

        if (from.getBlockX() == to.getBlockX()
                && from.getBlockY() == to.getBlockY()
                && from.getBlockZ() == to.getBlockZ()) {
            return;
        }

        Material material = borderService.getVisualBorderBlock();
        if (material == null || material == Material.AIR || !material.isBlock()) {
            clearPlayer(player);
            return;
        }

        World world = to.getWorld();
        if (world == null) {
            return;
        }

        Set<BlockPos> nextPositions = computePositions(world, to);
        Set<BlockPos> previousPositions = shownBlocks.getOrDefault(player.getUniqueId(), Set.of());
        if (nextPositions.isEmpty() && previousPositions.isEmpty()) {
            return;
        }

        Location reusableLoc = new Location(world, 0, 0, 0);
        String worldName = world.getName();

        for (BlockPos pos : previousPositions) {
            if (!nextPositions.contains(pos) && isReachable(world, worldName, pos)) {
                reusableLoc.set(pos.x(), pos.y(), pos.z());
                player.sendBlockChange(reusableLoc, world.getBlockAt(pos.x(), pos.y(), pos.z()).getBlockData());
            }
        }

        if (nextPositions.isEmpty()) {
            shownBlocks.remove(player.getUniqueId());
            return;
        }

        BlockData borderData = getBorderData(material);
        Set<BlockPos> rendered = new HashSet<>(nextPositions.size());
        for (BlockPos pos : nextPositions) {
            if (isReachable(world, worldName, pos)
                    && world.getBlockAt(pos.x(), pos.y(), pos.z()).getType().isAir()) {
                rendered.add(pos);
                if (!previousPositions.contains(pos)) {
                    reusableLoc.set(pos.x(), pos.y(), pos.z());
                    player.sendBlockChange(reusableLoc, borderData);
                }
            }
        }

        if (rendered.isEmpty()) {
            shownBlocks.remove(player.getUniqueId());
        } else {
            shownBlocks.put(player.getUniqueId(), rendered);
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        shownBlocks.remove(event.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onPlayerChangedWorld(PlayerChangedWorldEvent event) {
        shownBlocks.remove(event.getPlayer().getUniqueId());
    }

    public void clearPlayer(Player player) {
        Set<BlockPos> previous = shownBlocks.remove(player.getUniqueId());
        if (previous == null || previous.isEmpty()) {
            return;
        }
        World world = player.getWorld();
        String worldName = world.getName();
        Location reusableLoc = new Location(world, 0, 0, 0);
        for (BlockPos pos : previous) {
            if (isReachable(world, worldName, pos)) {
                reusableLoc.set(pos.x(), pos.y(), pos.z());
                player.sendBlockChange(reusableLoc, world.getBlockAt(pos.x(), pos.y(), pos.z()).getBlockData());
            }
        }
    }

    /** False for blocks the player teleported away from into another Canvas region; the client dropped those chunks. */
    private static boolean isReachable(World world, String worldName, BlockPos pos) {
        return pos.worldName().equals(worldName) && Bukkit.isOwnedByCurrentRegion(world, pos.x() >> 4, pos.z() >> 4);
    }

    private BlockData getBorderData(Material material) {
        BlockData data = cachedBlockData;
        if (data == null || data.getMaterial() != material) {
            data = material.createBlockData();
            cachedBlockData = data;
        }
        return data;
    }

    private Set<BlockPos> computePositions(World world, Location location) {
        BorderProvider borderProvider =
                world.getEnvironment() == World.Environment.NETHER ? netherBorderProvider : overworldBorderProvider;

        int minX = borderProvider.getMinX();
        int maxX = borderProvider.getMaxX();
        int minZ = borderProvider.getMinZ();
        int maxZ = borderProvider.getMaxZ();

        int playerX = location.getBlockX();
        int playerZ = location.getBlockZ();

        int closestX = closest(playerX, minX, maxX);
        int closestZ = closest(playerZ, minZ, maxZ);

        boolean nearXBorder = Math.abs(playerX - closestX) < RENDER_DISTANCE;
        boolean nearZBorder = Math.abs(playerZ - closestZ) < RENDER_DISTANCE;

        if (!nearXBorder && !nearZBorder) {
            return Set.of();
        }

        Set<BlockPos> positions = new HashSet<>();
        int baseY = location.getBlockY();

        if (nearXBorder) {
            generateBorderLine(positions, world.getName(), closestX, baseY, playerZ, minZ, maxZ, true);
        }

        if (nearZBorder) {
            generateBorderLine(positions, world.getName(), playerX, baseY, closestZ, minX, maxX, false);
        }

        return positions;
    }

    private void generateBorderLine(
            Set<BlockPos> positions,
            String worldName,
            int fixedX,
            int baseY,
            int fixedZ,
            int min,
            int max,
            boolean isXAxis) {
        int lo = Math.min(min, max);
        int hi = Math.max(min, max);

        for (int yOffset = -VERTICAL_RANGE; yOffset <= VERTICAL_RANGE; yOffset++) {
            int y = baseY + yOffset;
            for (int offset = -VERTICAL_RANGE; offset <= VERTICAL_RANGE; offset++) {
                int variableCoord = isXAxis ? fixedZ + offset : fixedX + offset;
                if (variableCoord >= lo && variableCoord <= hi) {
                    int x = isXAxis ? fixedX : variableCoord;
                    int z = isXAxis ? variableCoord : fixedZ;
                    positions.add(new BlockPos(worldName, x, y, z));
                }
            }
        }
    }

    private int closest(int target, int a, int b) {
        return Math.abs(target - a) <= Math.abs(target - b) ? a : b;
    }

    private record BlockPos(String worldName, int x, int y, int z) {}
}
