package org.hanayori.scilla.utils;

import lombok.experimental.UtilityClass;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.hanayori.scilla.metadata.MetaStorage;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@UtilityClass
public class Metadata {

    private final Map<UUID, MetaStorage> PLAYER_META = new ConcurrentHashMap<>();
    private final Map<UUID, MetaStorage> ENTITY_META = new ConcurrentHashMap<>();
    private final Map<BlockKey, MetaStorage> BLOCK_META = new ConcurrentHashMap<>();

    public MetaStorage provideForPlayer(Player player) {
        return provideForPlayer(player.getUniqueId());
    }

    public MetaStorage provideForPlayer(UUID uniqueId) {
        return PLAYER_META.computeIfAbsent(uniqueId, k -> MetaStorage.create());
    }

    public MetaStorage provideForEntity(Entity entity) {
        return ENTITY_META.computeIfAbsent(entity.getUniqueId(), k -> MetaStorage.create());
    }

    public MetaStorage provideForBlock(Block block) {
        BlockKey key = new BlockKey(block.getWorld().getUID(), block.getX(), block.getY(), block.getZ());
        return BLOCK_META.computeIfAbsent(key, k -> MetaStorage.create());
    }

    public void clearPlayer(UUID uniqueId) {
        PLAYER_META.remove(uniqueId);
    }

    public void clearEntity(UUID uniqueId) {
        ENTITY_META.remove(uniqueId);
    }

    public void clearBlock(Block block) {
        BLOCK_META.remove(new BlockKey(block.getWorld().getUID(), block.getX(), block.getY(), block.getZ()));
    }

    public void clearBlocksInWorld(World world) {
        UUID worldId = world.getUID();
        BLOCK_META.keySet().removeIf(key -> key.worldId().equals(worldId));
    }

    public void clearAll() {
        PLAYER_META.clear();
        ENTITY_META.clear();
        BLOCK_META.clear();
    }

    private record BlockKey(UUID worldId, int x, int y, int z) {}
}
