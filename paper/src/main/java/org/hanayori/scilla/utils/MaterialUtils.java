package org.hanayori.scilla.utils;

import lombok.experimental.UtilityClass;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.block.Block;

@UtilityClass
public class MaterialUtils {

    public boolean isFlower(Block block) {
        if (block == null) {
            return false;
        }
        Material type = block.getType();
        return Tag.FLOWERS.isTagged(type)
                || type == Material.PITCHER_PLANT
                || type == Material.TORCHFLOWER
                || type == Material.CLOSED_EYEBLOSSOM
                || type == Material.OPEN_EYEBLOSSOM
                || type == Material.WITHER_ROSE;
    }

    public boolean isDoublePlant(Block block) {
        if (block == null) {
            return false;
        }
        return switch (block.getType()) {
            case SUNFLOWER, LILAC, ROSE_BUSH, PEONY, TALL_GRASS, LARGE_FERN, PITCHER_PLANT -> true;
            default -> false;
        };
    }

    public Material getMaterial(Material material) {
        return material != null ? material : Material.REDSTONE_BLOCK;
    }

    public boolean match(Block block, Material material) {
        return block != null && material != null && block.getType() == material;
    }
}
