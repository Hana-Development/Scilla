package org.hanayori.scilla.manager.world;

import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Registry;
import org.bukkit.World;
import org.bukkit.block.Biome;
import org.bukkit.generator.BiomeParameterPoint;
import org.bukkit.generator.BiomeProvider;
import org.bukkit.generator.WorldInfo;
import org.bukkit.util.noise.SimplexOctaveGenerator;
import org.hanayori.scilla.config.impl.WorldConfig;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

@Slf4j
public class ScillaBiomeProvider extends BiomeProvider {

    private static final long BIOME_PATCH_SEED_SALT = 0x5A17B10EL;
    private static final double BIOME_PATCH_SCALE = 0.004;

    private static final Set<String> NETHER_BIOME_KEYS = Set.of(
            "nether_wastes",
            "soul_sand_valley",
            "crimson_forest",
            "warped_forest",
            "basalt_deltas");

    private static final Set<String> END_AND_VOID_BIOME_KEYS = Set.of(
            "the_end",
            "small_end_islands",
            "end_midlands",
            "end_highlands",
            "end_barrens",
            "the_void");

    @Getter
    private final Biome centerBiome;

    @Getter
    private final int centerRange;

    private final Map<Biome, List<Biome>> replacements;
    private final Map<Long, SimplexOctaveGenerator> patchNoiseCache = new ConcurrentHashMap<>();

    public ScillaBiomeProvider(Biome centerBiome, int centerRange, Map<Biome, List<Biome>> replacements) {
        this.centerBiome = centerBiome;
        this.centerRange = Math.max(0, centerRange);
        if (replacements == null) {
            this.replacements = Collections.emptyMap();
        } else {
            Map<Biome, List<Biome>> copy = new LinkedHashMap<>();
            replacements.forEach((k, v) -> copy.put(k, List.copyOf(v)));
            this.replacements = Collections.unmodifiableMap(copy);
        }
    }

    public static ScillaBiomeProvider fromConfig(WorldConfig.WorldGeneratorConfig config) {
        return fromConfig(config, BiomeResolver::resolve);
    }

    static ScillaBiomeProvider fromConfig(
            WorldConfig.WorldGeneratorConfig config, Function<String, Biome> resolver) {
        if (config == null || !config.isEnabled()) {
            return null;
        }

        Biome centerBiome = null;
        int centerRange = 0;
        WorldConfig.CenterBiome centerCfg = config.getCenterBiome();
        if (centerCfg != null && centerCfg.isEnabled() && centerCfg.getRange() >= 0) {
            centerBiome = resolver.apply(centerCfg.getBiome());
            if (centerBiome != null) {
                centerRange = centerCfg.getRange();
            }
        }

        Map<Biome, List<Biome>> replacements = new LinkedHashMap<>();
        WorldConfig.BiomeReplacement replaceCfg = config.getBiomeReplacement();
        if (replaceCfg != null && replaceCfg.isEnabled() && replaceCfg.getReplacements() != null) {
            for (Map.Entry<String, String> entry : replaceCfg.getReplacements().entrySet()) {
                Biome source = resolver.apply(entry.getKey());
                if (source == null) {
                    continue;
                }
                List<Biome> targets = resolveTargets(entry.getValue(), source, resolver);
                if (!targets.isEmpty()) {
                    replacements.put(source, targets);
                }
            }
        }

        if (centerBiome == null && replacements.isEmpty()) {
            return null;
        }

        return new ScillaBiomeProvider(centerBiome, centerRange, replacements);
    }

    static <T> List<T> resolveTargets(String rawTargets, T source, Function<String, T> resolver) {
        if (rawTargets == null || rawTargets.isBlank()) {
            return Collections.emptyList();
        }
        List<T> targets = new ArrayList<>();
        for (String part : rawTargets.split(",")) {
            String trimmed = part.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            T resolved = resolver.apply(trimmed);
            if (resolved != null && !targets.contains(resolved)) {
                targets.add(resolved);
            }
        }
        if (targets.size() == 1 && targets.getFirst().equals(source)) {
            return Collections.emptyList();
        }
        return targets;
    }

    public static boolean isInCenterRange(int x, int z, int range) {
        return range >= 0 && Math.abs(x) <= range && Math.abs(z) <= range;
    }

    public static <T> T resolveMapped(
            int x, int z, T vanilla, T center, int centerRange, Map<T, List<T>> replacements, SimplexOctaveGenerator noise) {
        if (center != null && isInCenterRange(x, z, centerRange)) {
            return center;
        }
        if (replacements == null) {
            return vanilla;
        }
        List<T> targets = replacements.get(vanilla);
        if (targets == null || targets.isEmpty()) {
            return vanilla;
        }
        if (targets.size() == 1 || noise == null) {
            return targets.getFirst();
        }
        double sample = noise.noise(x, z, 0.5, 0.5, true); // [-1.0 .. 1.0]
        double normalized = Math.clamp((sample + 1.0) * 0.5, 0.0, 0.999999);
        int index = (int) (normalized * targets.size());
        return targets.get(index);
    }

    public boolean isInCenterRange(int x, int z) {
        return centerBiome != null && isInCenterRange(x, z, centerRange);
    }

    @Override
    public Biome getBiome(WorldInfo worldInfo, int x, int y, int z) {
        if (isInCenterRange(x, z)) {
            return centerBiome;
        }
        Biome vanilla = worldInfo.vanillaBiomeProvider().getBiome(worldInfo, x, y, z);
        return pickReplacement(worldInfo.getSeed(), x, z, vanilla);
    }

    @Override
    public Biome getBiome(WorldInfo worldInfo, int x, int y, int z, BiomeParameterPoint biomeParameterPoint) {
        if (isInCenterRange(x, z)) {
            return centerBiome;
        }
        Biome vanilla = worldInfo.vanillaBiomeProvider().getBiome(worldInfo, x, y, z, biomeParameterPoint);
        return pickReplacement(worldInfo.getSeed(), x, z, vanilla);
    }

    private Biome pickReplacement(long seed, int x, int z, Biome vanilla) {
        List<Biome> targets = replacements.get(vanilla);
        if (targets == null || targets.isEmpty()) {
            return vanilla;
        }
        if (targets.size() == 1) {
            return targets.getFirst();
        }
        return resolveMapped(x, z, vanilla, null, -1, replacements, getPatchNoise(seed));
    }

    private SimplexOctaveGenerator getPatchNoise(long seed) {
        return patchNoiseCache.computeIfAbsent(seed, s -> {
            SimplexOctaveGenerator generator = new SimplexOctaveGenerator(s ^ BIOME_PATCH_SEED_SALT, 2);
            generator.setScale(BIOME_PATCH_SCALE);
            return generator;
        });
    }

    static boolean isBiomeForEnvironment(World.Environment environment, String biomeKey) {
        if (biomeKey == null || "custom".equals(biomeKey)) {
            return false;
        }
        return switch (environment) {
            case NETHER -> NETHER_BIOME_KEYS.contains(biomeKey);
            case NORMAL -> !NETHER_BIOME_KEYS.contains(biomeKey) && !END_AND_VOID_BIOME_KEYS.contains(biomeKey);
            case THE_END -> END_AND_VOID_BIOME_KEYS.contains(biomeKey) && !"the_void".equals(biomeKey);
            default -> true;
        };
    }

    @Override
    public List<Biome> getBiomes(WorldInfo worldInfo) {
        // Avoid calling worldInfo.vanillaBiomeProvider() here: Paper invokes getBiomes()
        // during ServerChunkCache.<init> before ServerLevel.chunkSource is assigned.
        Set<Biome> biomes = new LinkedHashSet<>();
        Registry<Biome> registry = RegistryAccess.registryAccess().getRegistry(RegistryKey.BIOME);
        World.Environment environment = worldInfo.getEnvironment();
        for (Biome biome : registry) {
            if (isBiomeForEnvironment(environment, biome.getKey().getKey())) {
                List<Biome> targets = replacements.get(biome);
                if (targets != null && !targets.isEmpty()) {
                    biomes.addAll(targets);
                } else {
                    biomes.add(biome);
                }
            }
        }
        if (centerBiome != null) {
            biomes.add(centerBiome);
        }
        return List.copyOf(biomes);
    }

    public Map<Biome, List<Biome>> getReplacements() {
        return replacements;
    }
}
