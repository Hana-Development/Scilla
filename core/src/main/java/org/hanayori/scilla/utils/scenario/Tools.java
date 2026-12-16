package org.hanayori.scilla.utils.scenario;

import lombok.experimental.UtilityClass;
import org.bukkit.Material;

import java.util.EnumMap;
import java.util.Map;

@UtilityClass
public class Tools {

    private static final Map<Material, Boolean> MAP = new EnumMap<>(Material.class);

    static {
        MAP.put(Material.NETHERITE_SWORD, false);
        MAP.put(Material.DIAMOND_SWORD, false);
        MAP.put(Material.GOLDEN_SWORD, false);
        MAP.put(Material.IRON_SWORD, false);
        MAP.put(Material.STONE_SWORD, false);
        MAP.put(Material.WOODEN_SWORD, false);

        for (Material material : new Material[] {
            Material.NETHERITE_PICKAXE, Material.NETHERITE_AXE, Material.NETHERITE_SHOVEL, Material.NETHERITE_HOE,
            Material.DIAMOND_PICKAXE, Material.DIAMOND_AXE, Material.DIAMOND_SHOVEL, Material.DIAMOND_HOE,
            Material.GOLDEN_PICKAXE, Material.GOLDEN_AXE, Material.GOLDEN_SHOVEL, Material.GOLDEN_HOE,
            Material.IRON_PICKAXE, Material.IRON_AXE, Material.IRON_SHOVEL, Material.IRON_HOE,
            Material.STONE_PICKAXE, Material.STONE_AXE, Material.STONE_SHOVEL, Material.STONE_HOE,
            Material.WOODEN_PICKAXE, Material.WOODEN_AXE, Material.WOODEN_SHOVEL, Material.WOODEN_HOE
        }) {
            MAP.put(material, true);
        }
    }

    public boolean isTool(Material material) {
        return isTool(material, false);
    }

    public boolean isTool(Material material, boolean includeSword) {
        if (material == null) {
            return false;
        }
        return includeSword ? MAP.containsKey(material) : MAP.getOrDefault(material, false);
    }

    public boolean isArmor(Material material) {
        if (material == null) {
            return false;
        }
        String name = material.name();
        return name.endsWith("_HELMET")
                || name.endsWith("_CHESTPLATE")
                || name.endsWith("_LEGGINGS")
                || name.endsWith("_BOOTS");
    }
}
