package org.hanayori.scilla.manager.world;

import org.bukkit.World;
import org.bukkit.generator.BiomeProvider;
import org.bukkit.generator.BlockPopulator;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.generator.WorldInfo;
import org.hanayori.scilla.config.impl.WorldConfig;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ScillaChunkGenerator extends ChunkGenerator {

    private final ScillaBiomeProvider biomeProvider;
    private final OceanTerrainReplacer terrainReplacer;
    private final List<BlockPopulator> populators;

    public ScillaChunkGenerator(
            ScillaBiomeProvider biomeProvider,
            OceanTerrainReplacer terrainReplacer,
            List<BlockPopulator> populators) {
        this.biomeProvider = biomeProvider;
        this.terrainReplacer = terrainReplacer;
        this.populators = List.copyOf(populators);
    }

    public static ScillaChunkGenerator fromConfig(
            World.Environment environment,
            WorldConfig.WorldGeneratorConfig config,
            ScillaBiomeProvider biomeProvider) {
        if (config == null || !config.isEnabled()) {
            return null;
        }

        WorldConfig.CenterBiome centerCfg = config.getCenterBiome();
        WorldConfig.BiomeReplacement replaceCfg = config.getBiomeReplacement();
        boolean centerDryLand = environment == World.Environment.NORMAL
                && centerCfg != null
                && centerCfg.isEnabled()
                && centerCfg.isDryLand()
                && centerCfg.getRange() >= 0;
        boolean replaceBiomeTerrain = environment == World.Environment.NORMAL
                && replaceCfg != null
                && replaceCfg.isEnabled()
                && biomeProvider != null
                && !biomeProvider.getReplacements().isEmpty();

        OceanTerrainReplacer terrainReplacer = (centerDryLand || replaceBiomeTerrain)
                ? new OceanTerrainReplacer(
                        centerDryLand,
                        centerCfg != null ? centerCfg.getRange() : 0,
                        replaceBiomeTerrain,
                        biomeProvider != null ? biomeProvider.getReplacements() : null)
                : null;

        List<BlockPopulator> populators = new ArrayList<>();
        CustomOrePopulator orePopulator = CustomOrePopulator.fromConfig(environment, config.getOres());
        if (orePopulator != null) {
            populators.add(orePopulator);
        }

        if (terrainReplacer == null && populators.isEmpty()) {
            return null;
        }

        return new ScillaChunkGenerator(biomeProvider, terrainReplacer, populators);
    }

    @Override
    public void generateNoise(WorldInfo worldInfo, Random random, int chunkX, int chunkZ, ChunkData chunkData) {
        if (terrainReplacer != null) {
            terrainReplacer.applyNoise(worldInfo, chunkX, chunkZ, chunkData);
        }
    }

    public boolean hasTerrainReplacer() {
        return terrainReplacer != null;
    }

    @Override
    public BiomeProvider getDefaultBiomeProvider(WorldInfo worldInfo) {
        return biomeProvider;
    }

    @Override
    public List<BlockPopulator> getDefaultPopulators(World world) {
        return populators;
    }

    @Override
    public boolean shouldGenerateNoise() {
        return true;
    }

    @Override
    public boolean shouldGenerateSurface() {
        return true;
    }

    @Override
    public boolean shouldGenerateCaves() {
        return true;
    }

    @Override
    public boolean shouldGenerateDecorations() {
        return true;
    }

    @Override
    public boolean shouldGenerateMobs() {
        return true;
    }

    @Override
    public boolean shouldGenerateStructures() {
        return true;
    }
}
