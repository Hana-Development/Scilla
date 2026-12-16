package org.hanayori.scilla.utils.scenario;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;
import org.hanayori.aster.component.PostInit;
import org.hanayori.aster.component.Service;
import org.hanayori.scilla.Scilla;
import org.hanayori.scilla.utils.ItemStackUtils;
import org.hanayori.scilla.utils.LootTableHelper;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class RandomizerUtils {

    private Set<ItemStack> available;
    private Map<Material, Object> partneredBlock;
    private Map<EntityType, Material> partneredEntity;

    @Getter
    private LootTableHelper lootTableHelper;

    public static RandomizerUtils get() {
        return Scilla.getService(RandomizerUtils.class);
    }

    @PostInit
    public void onPostInit() {
        available = new HashSet<>();
        partneredBlock = new ConcurrentHashMap<>();
        partneredEntity = new ConcurrentHashMap<>();
        registerPartner();
    }

    private void registerPartner() {
        for (Material material : Material.values()) {
            if (!material.isLegacy() && material.isItem() && !material.isAir()) {
                available.add(ItemStackUtils.of(material));
            }
        }

        List<ItemStack> remaining = new ArrayList<>();
        List<Material> materials = new ArrayList<>(Arrays.asList(Material.values()));
        materials.removeIf(m -> m.isLegacy() || !m.isBlock());
        Collections.shuffle(materials);

        lootTableHelper = new LootTableHelper();
        int lootTableCount = Math.min(lootTableHelper.getLootTables().size(), materials.size());
        for (int i = 0; i < lootTableCount; i++) {
            Material material = materials.removeFirst();
            partneredBlock.put(material, i);
        }

        for (Material material : materials) {
            if (remaining.isEmpty()) {
                remaining.addAll(available);
                Collections.shuffle(remaining);
            }

            ItemStack item = remaining.removeFirst();
            partneredBlock.put(material, item.getType());
        }

        for (EntityType entityType : EntityType.values()) {
            if (remaining.isEmpty()) {
                remaining.addAll(available);
                Collections.shuffle(remaining);
            }

            if (entityType == EntityType.PLAYER || entityType == EntityType.UNKNOWN) {
                continue;
            }

            ItemStack item = remaining.removeFirst();
            partneredEntity.put(entityType, item.getType());
        }
    }

    public Object getDropItem(Block block) {
        return partneredBlock.get(block.getType());
    }

    public ItemStack getDropItem(EntityType entityType) {
        Material material = partneredEntity.get(entityType);
        Objects.requireNonNull(material, "Failed to find a Partnered item with " + entityType.name());

        return ItemStackUtils.of(material);
    }
}
