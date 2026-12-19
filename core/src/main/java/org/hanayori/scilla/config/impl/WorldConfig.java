package org.hanayori.scilla.config.impl;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bukkit.Material;
import org.hanayori.aster.component.Service;
import org.hanayori.aster.config.Comment;
import org.hanayori.aster.config.ConfigFile;

import java.util.LinkedHashMap;
import java.util.Map;

@Getter
@Setter
@Service
public final class WorldConfig extends ConfigFile {

    @Comment("Custom world generator settings for the UHC overworld.")
    private WorldGeneratorConfig overworld = WorldGeneratorConfig.defaultOverworld();

    public WorldConfig() {
        super("world");
    }

    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    public static class WorldGeneratorConfig {

        @Comment("If true, the custom world generator settings below will be applied when creating this world.")
        private boolean enabled = true;

        @Comment("Force a specific biome around x:0, z:0 within the configured range.")
        private CenterBiome centerBiome = new CenterBiome();

        @Comment("Replace specific vanilla biomes with other biomes across the entire world.")
        private BiomeReplacement biomeReplacement = new BiomeReplacement();

        @Comment("Custom per-ore generation settings.")
        private Ores ores = new Ores();

        public static WorldGeneratorConfig defaultOverworld() {
            CenterBiome center = new CenterBiome();

            Map<String, String> replacements = new LinkedHashMap<>();
            replacements.put("ocean", "plains, forest, birch_forest, sunflower_plains");
            replacements.put("deep_ocean", "plains, forest, dark_forest, meadow");
            replacements.put("cold_ocean", "taiga, plains, birch_forest");
            replacements.put("deep_cold_ocean", "taiga, old_growth_spruce_taiga, forest");
            replacements.put("lukewarm_ocean", "plains, savanna, forest");
            replacements.put("deep_lukewarm_ocean", "savanna, plains, sunflower_plains");
            replacements.put("warm_ocean", "desert, savanna, plains");
            replacements.put("frozen_ocean", "snowy_plains, snowy_taiga, taiga");
            replacements.put("deep_frozen_ocean", "snowy_taiga, snowy_plains, grove");
            BiomeReplacement biomeReplacement = new BiomeReplacement(true, replacements);

            Map<String, OreConfig> oreEntries = new LinkedHashMap<>();
            oreEntries.put(
                    "coal",
                    new OreConfig(true, Material.COAL_ORE, Material.DEEPSLATE_COAL_ORE, false, 0, 128, 14, 12, 1.0));
            oreEntries.put(
                    "copper",
                    new OreConfig(
                            true, Material.COPPER_ORE, Material.DEEPSLATE_COPPER_ORE, false, -16, 112, 10, 8, 1.0));
            oreEntries.put(
                    "iron",
                    new OreConfig(true, Material.IRON_ORE, Material.DEEPSLATE_IRON_ORE, false, -64, 72, 9, 12, 1.0));
            oreEntries.put(
                    "gold",
                    new OreConfig(true, Material.GOLD_ORE, Material.DEEPSLATE_GOLD_ORE, false, -64, 32, 9, 6, 1.0));
            oreEntries.put(
                    "redstone",
                    new OreConfig(
                            true, Material.REDSTONE_ORE, Material.DEEPSLATE_REDSTONE_ORE, false, -64, 15, 8, 6, 1.0));
            oreEntries.put(
                    "lapis",
                    new OreConfig(true, Material.LAPIS_ORE, Material.DEEPSLATE_LAPIS_ORE, false, -64, 64, 7, 4, 1.0));
            oreEntries.put(
                    "diamond",
                    new OreConfig(
                            true, Material.DIAMOND_ORE, Material.DEEPSLATE_DIAMOND_ORE, false, -64, 16, 8, 5, 1.0));
            oreEntries.put(
                    "emerald",
                    new OreConfig(
                            true, Material.EMERALD_ORE, Material.DEEPSLATE_EMERALD_ORE, false, -16, 128, 3, 2, 0.5));
            Ores ores = new Ores(false, oreEntries);

            return new WorldGeneratorConfig(true, center, biomeReplacement, ores);
        }
    }

    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    public static class CenterBiome {

        @Comment("If true, all blocks within [-range, +range] around x:0, z:0 will generate with the configured biome.")
        private boolean enabled = true;

        @Comment({
            "The radius in blocks from x:0, z:0 where the center biome is forced.",
            "The edge is uneven and reaches 1-30 blocks further, so it doesn't look like a straight cut."
        })
        private int range = 100;

        @Comment({
            "The Minecraft biome key(s) to force at the center (e.g. plains, desert).",
            "With a comma-separated list (e.g. plains, desert, savanna), each new world randomly uses one of them."
        })
        private String biome = "plains, desert";

        @Comment({
            "Overworld only: if true, any ocean or water at sea level inside the center range",
            "will be filled in as dry land matching the center biome."
        })
        private boolean dryLand = true;

        @Comment("If true, structures (villages, mineshafts, etc.) can generate in the center biome.")
        private boolean structure = false;
    }

    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    public static class BiomeReplacement {

        @Comment("If true, biomes listed in 'replacements' will be swapped to their target biome.")
        private boolean enabled = true;

        @Comment({
            "Map of source biome key -> replacement biome key(s).",
            "Provide a single biome (e.g. ocean: plains) or a comma-separated list",
            "(e.g. ocean: plains, forest, birch_forest) to split large replaced regions into natural biome patches.",
            "Keys are Minecraft biome IDs (with or without the 'minecraft:' prefix)."
        })
        private Map<String, String> replacements = new LinkedHashMap<>();
    }

    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Ores {

        @Comment("If true, custom ore generation below will run during chunk population.")
        private boolean enabled = false;

        @Comment("Per-ore generation settings.")
        private Map<String, OreConfig> entries = new LinkedHashMap<>();
    }

    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    public static class OreConfig {

        @Comment("If true, this ore entry will be processed.")
        private boolean enabled = true;

        @Comment("Primary ore block material (used in stone / netherrack).")
        private Material material = Material.DIAMOND_ORE;

        @Comment("Deepslate ore variant used when replacing deepslate/tuff (set to AIR if none).")
        private Material deepslateMaterial = Material.AIR;

        @Comment({
            "If true, vanilla blocks of this ore are stripped from each chunk before spawning custom veins.",
            "If false, custom veins are added on top of vanilla generation."
        })
        private boolean replaceVanilla = false;

        @Comment("Minimum Y level where veins can generate.")
        private int minY = -64;

        @Comment("Maximum Y level where veins can generate.")
        private int maxY = 16;

        @Comment("Target number of blocks per ore vein.")
        private int veinSize = 8;

        @Comment("Number of vein generation attempts per chunk.")
        private int veinsPerChunk = 5;

        @Comment("Probability (0.0 to 1.0) for each vein attempt to spawn.")
        private double chance = 1.0;
    }
}
