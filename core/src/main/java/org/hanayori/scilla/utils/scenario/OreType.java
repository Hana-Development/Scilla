package org.hanayori.scilla.utils.scenario;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

@Getter
@RequiredArgsConstructor
public enum OreType {
    COAL_ORE(Material.COAL_ORE, Material.COAL, Material.COAL, 1, 1),
    DEEPSLATE_COAL_ORE(Material.DEEPSLATE_COAL_ORE, Material.COAL, Material.COAL, 1, 1),

    IRON_ORE(Material.IRON_ORE, Material.RAW_IRON, Material.IRON_INGOT, 1, 1),
    DEEPSLATE_IRON_ORE(Material.DEEPSLATE_IRON_ORE, Material.RAW_IRON, Material.IRON_INGOT, 1, 1),
    RAW_IRON_BLOCK(Material.RAW_IRON_BLOCK, Material.RAW_IRON_BLOCK, Material.IRON_BLOCK, 1, 9),

    GOLD_ORE(Material.GOLD_ORE, Material.RAW_GOLD, Material.GOLD_INGOT, 1, 3),
    DEEPSLATE_GOLD_ORE(Material.DEEPSLATE_GOLD_ORE, Material.RAW_GOLD, Material.GOLD_INGOT, 1, 3),
    RAW_GOLD_BLOCK(Material.RAW_GOLD_BLOCK, Material.RAW_GOLD_BLOCK, Material.GOLD_BLOCK, 1, 27),
    NETHER_GOLD_ORE(Material.NETHER_GOLD_ORE, Material.GOLD_NUGGET, Material.GOLD_INGOT, 3, 1),

    COPPER_ORE(Material.COPPER_ORE, Material.RAW_COPPER, Material.COPPER_INGOT, 2, 1),
    DEEPSLATE_COPPER_ORE(Material.DEEPSLATE_COPPER_ORE, Material.RAW_COPPER, Material.COPPER_INGOT, 2, 1),
    RAW_COPPER_BLOCK(Material.RAW_COPPER_BLOCK, Material.RAW_COPPER_BLOCK, Material.COPPER_BLOCK, 1, 9),

    REDSTONE_ORE(Material.REDSTONE_ORE, Material.REDSTONE, Material.REDSTONE, 4, 2),
    DEEPSLATE_REDSTONE_ORE(Material.DEEPSLATE_REDSTONE_ORE, Material.REDSTONE, Material.REDSTONE, 4, 2),

    LAPIS_ORE(Material.LAPIS_ORE, Material.LAPIS_LAZULI, Material.LAPIS_LAZULI, 5, 2),
    DEEPSLATE_LAPIS_ORE(Material.DEEPSLATE_LAPIS_ORE, Material.LAPIS_LAZULI, Material.LAPIS_LAZULI, 5, 2),

    QUARTZ_ORE(Material.NETHER_QUARTZ_ORE, Material.QUARTZ, Material.QUARTZ, 1, 2),

    DIAMOND_ORE(Material.DIAMOND_ORE, Material.DIAMOND, Material.DIAMOND, 1, 4),
    DEEPSLATE_DIAMOND_ORE(Material.DEEPSLATE_DIAMOND_ORE, Material.DIAMOND, Material.DIAMOND, 1, 4),

    EMERALD_ORE(Material.EMERALD_ORE, Material.EMERALD, Material.EMERALD, 1, 4),
    DEEPSLATE_EMERALD_ORE(Material.DEEPSLATE_EMERALD_ORE, Material.EMERALD, Material.EMERALD, 1, 4);

    private static final Map<Material, OreType> BY_INPUT = new EnumMap<>(Material.class);

    static {
        for (OreType oreType : values()) {
            BY_INPUT.put(oreType.input, oreType);
        }
    }

    private final Material input;
    private final Material output;
    private final Material smelted;
    private final int baseAmount;
    private final int exp;

    public static Optional<OreType> get(Material material) {
        if (material == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(BY_INPUT.get(material));
    }
}
