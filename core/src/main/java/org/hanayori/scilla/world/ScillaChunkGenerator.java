package org.hanayori.scilla.world;

import lombok.RequiredArgsConstructor;
import org.bukkit.World;
import org.bukkit.generator.BiomeProvider;
import org.bukkit.generator.BlockPopulator;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.generator.WorldInfo;
import org.bukkit.util.BoundingBox;
import org.hanayori.scilla.config.impl.WorldConfig;

import java.nio.file.Path;
import java.util.List;
import java.util.Random;

@RequiredArgsConstructor
public class ScillaChunkGenerator extends ChunkGenerator {

    private final ScillaBiomeProvider biomeProvider;
    private final OceanTerrainReplacer terrainReplacer;
    private final CenterArea structureFreeArea;
    private final List<BlockPopulator> populators;
    private final CaveGenerator caveGenerator;
    private final GroundFlattener groundFlattener;

    public static ScillaChunkGenerator fromConfig(
            World.Environment environment,
            WorldConfig.WorldGeneratorConfig config,
            ScillaBiomeProvider biomeProvider) {
        if (config == null || !config.isEnabled()) {
            return null;
        }

        WorldConfig.CenterBiome centerCfg = config.getCenterBiome();
        WorldConfig.BiomeReplacement replaceCfg = config.getBiomeReplacement();
        boolean centerEnabled = environment == World.Environment.NORMAL
                && centerCfg != null
                && centerCfg.isEnabled()
                && centerCfg.getRange() >= 0;
        boolean centerDryLand = centerEnabled && centerCfg.isDryLand();
        boolean replaceBiomeTerrain = environment == World.Environment.NORMAL
                && replaceCfg != null
                && replaceCfg.isEnabled()
                && biomeProvider != null
                && !biomeProvider.getReplacements().isEmpty();

        GroundFlattener groundFlattener =
                centerEnabled && centerCfg.isFlatGround() ? new GroundFlattener(centerCfg.getRange()) : null;

        // The flattener needs the structures that the terrain replacer remembers
        OceanTerrainReplacer terrainReplacer = (centerDryLand || replaceBiomeTerrain || groundFlattener != null)
                ? new OceanTerrainReplacer(
                        centerDryLand,
                        centerCfg != null ? centerCfg.getRange() : 0,
                        replaceBiomeTerrain,
                        biomeProvider != null ? biomeProvider.getReplacements() : null)
                : null;

        CustomOrePopulator orePopulator = CustomOrePopulator.fromConfig(config.getOres());
        List<BlockPopulator> populators = orePopulator != null ? List.of(orePopulator) : List.of();

        CenterArea structureFreeArea =
                centerEnabled && !centerCfg.isStructure() ? new CenterArea(centerCfg.getRange()) : null;

        CenterArea coveredArea =
                centerEnabled && !centerCfg.isSurfaceCave() ? new CenterArea(centerCfg.getRange()) : null;
        CaveGenerator caveGenerator = CaveGenerator.fromConfig(config.getCaves(), coveredArea);

        if (terrainReplacer == null && structureFreeArea == null && populators.isEmpty() && caveGenerator == null) {
            return null;
        }

        return new ScillaChunkGenerator(
                biomeProvider, terrainReplacer, structureFreeArea, populators, caveGenerator, groundFlattener);
    }

    @Override
    public void generateNoise(WorldInfo worldInfo, Random random, int chunkX, int chunkZ, ChunkData chunkData) {
        if (terrainReplacer != null) {
            terrainReplacer.applyNoise(worldInfo, chunkX, chunkZ, chunkData);
        }
        if (caveGenerator != null) {
            caveGenerator.fillVanillaCaves(chunkData);
        }
    }

    @Override
    public void generateSurface(WorldInfo worldInfo, Random random, int chunkX, int chunkZ, ChunkData chunkData) {
        if (groundFlattener != null) {
            groundFlattener.flatten(
                    chunkX, chunkZ, terrainReplacer.getStructuresNear(chunkX, chunkZ), chunkData);
        }
    }

    @Override
    public void generateCaves(WorldInfo worldInfo, Random random, int chunkX, int chunkZ, ChunkData chunkData) {
        if (terrainReplacer != null) {
            terrainReplacer.drainCaves(worldInfo, chunkX, chunkZ, chunkData);
        }
        if (caveGenerator != null) {
            boolean allowOpenings = (terrainReplacer != null && terrainReplacer.isReplaceAllSurfaceWater())
                    || !OceanTerrainReplacer.isNearAquaticBiome(worldInfo, chunkX, chunkZ);
            caveGenerator.carve(worldInfo.getSeed(), chunkX, chunkZ, allowOpenings, chunkData);
        }
    }

    void loadStructures(Path worldPath) {
        if (terrainReplacer != null) {
            terrainReplacer.loadStructures(worldPath.resolve("scilla-structures.txt"));
        }
    }

    /** Returns false if the structure must not generate. */
    boolean acceptStructure(BoundingBox box, boolean buried) {
        if (structureFreeArea != null && structureFreeArea.mayOverlap(box)) {
            return false;
        }
        if (terrainReplacer != null && !buried) {
            terrainReplacer.addStructure(box);
        }
        return true;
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
        return caveGenerator == null;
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
