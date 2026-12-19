package org.hanayori.scilla.config.impl;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.hanayori.aster.component.Service;
import org.hanayori.aster.config.Comment;
import org.hanayori.aster.config.ConfigFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Getter
@Service
public final class ScenarioConfig extends ConfigFile {

    private ForbiddenAlchemy forbiddenAlchemy = new ForbiddenAlchemy();

    private FlowerPower flowerPower = new FlowerPower();

    private List<Homework> homework = List.of(
            new Homework(Material.DIRT, 32, 256),
            new Homework(Material.GLASS, 1, 64),
            new Homework(Material.TROPICAL_FISH, 1, 4),
            new Homework(Material.ROTTEN_FLESH, 1, 8),
            new Homework(Material.SPIDER_EYE, 1, 2),
            new Homework(Material.BONE, 1, 8),
            new Homework(Material.GUNPOWDER, 1, 3),
            new Homework(Material.PAPER, 8, 32),
            new Homework(Material.IRON_INGOT, 4, 32),
            new Homework(Material.WHITE_WOOL, 1, 8),
            new Homework(Material.COOKED_CHICKEN, 1, 16),
            new Homework(Material.COAL, 1, 64),
            new Homework(Material.COBBLESTONE, 64, 256),
            new Homework(Material.COBBLESTONE_STAIRS, 1, 30),
            new Homework(Material.APPLE, 4, 32),
            new Homework(Material.CHEST, 8, 64),
            new Homework(Material.RAIL, 1, 64),
            new Homework(Material.REDSTONE_BLOCK, 2, 6),
            new Homework(Material.LEVER, 24, 64),
            new Homework(Material.LADDER, 12, 64),
            new Homework(Material.BOOK, 1, 6),
            new Homework(Material.LEATHER, 1, 20),
            new Homework(Material.SADDLE, 1, 1),
            new Homework(Material.ITEM_FRAME, 1, 10),
            new Homework(Material.COMPASS, 1, 3),
            new Homework(Material.SAND, 64, 256),
            new Homework(Material.STONE, 8, 64),
            new Homework(Material.SUGAR, 1, 32),
            new Homework(Material.CLOCK, 1, 3),
            new Homework(Material.DIAMOND, 1, 4));

    public ScenarioConfig() {
        super("scenario");
    }

    @Getter
    public static class ForbiddenAlchemy {

        @Comment("The overall percentage chance (0-100) that mining Redstone Ore will drop a brewing ingredient.")
        private int chance = 10;

        @Comment({
            "A weighted table of brewing ingredients and their relative drop chances.",
            "The values represent weights, not exact percentages - higher numbers = more likely.",
            "For example, with the defaults:",
            "- NETHER_WART has weight 20 -> highest chance to drop.",
            "- SUGAR_CANE has weight 5 -> lower chance to drop.",
            "All weights are summed, and the probability is calculated proportionally."
        })
        private Map<Material, Integer> ingredients = Map.of(
                Material.BLAZE_ROD, 15,
                Material.BLAZE_POWDER, 17,
                Material.SUGAR, 13,
                Material.SUGAR_CANE, 5,
                Material.GLASS_BOTTLE, 10,
                Material.BREWING_STAND, 10,
                Material.GUNPOWDER, 10,
                Material.NETHER_WART, 20);
    }

    @Getter
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Homework {

        private Material material;
        private int minAmount;
        private int maxAmount;
    }

    @Getter
    public static class FlowerPower {

        @Comment({
            "The amount of experience points given when Flower Power drops.",
            "0 = no experience, 1 = 1 XP, 2 = 2 XP, etc."
        })
        private int expDrop = 1;

        @Comment("The maximum number of items that can drop at once.")
        private int maxDrop = 64;

        @Comment({
            "Items that are not allowed to be dropped by Flower Power.",
            "You can also list individual items using their Material name."
        })
        private List<Material> banned = createDefaultBannedList();

        private List<Material> createDefaultBannedList() {
            List<Material> mats = new ArrayList<>();

            mats.add(Material.BEDROCK);
            mats.add(Material.COMMAND_BLOCK);
            mats.add(Material.COMMAND_BLOCK_MINECART);
            mats.add(Material.CHAIN_COMMAND_BLOCK);
            mats.add(Material.REPEATING_COMMAND_BLOCK);
            mats.add(Material.END_PORTAL_FRAME);
            mats.add(Material.BARRIER);
            mats.add(Material.PLAYER_HEAD);
            mats.addAll(Tag.FLOWERS.getValues());
            mats.addAll(Tag.BANNERS.getValues());
            mats.addAll(Tag.BEDS.getValues());
            mats.addAll(Tag.WOOL.getValues());
            mats.addAll(Tag.WOOL_CARPETS.getValues());
            for (Material material : Material.values()) {
                String name = material.name();
                if (name.endsWith("_SPAWN_EGG") || name.equals("GLASS") || name.endsWith("_STAINED_GLASS")
                        || name.endsWith("_GLASS_PANE") || name.equals("GLASS_PANE") || name.equals("TINTED_GLASS")) {
                    mats.add(material);
                }
            }

            return mats;
        }
    }
}
