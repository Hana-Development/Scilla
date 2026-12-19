package org.hanayori.scilla.world;

import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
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
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
public class ScillaBiomeProvider extends BiomeProvider {

    private static final long BIOME_PATCH_SEED_SALT = 0x5A17B10EL;
    private static final long CENTER_BIOME_SEED_SALT = 0xCE27B10EL;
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

    private final List<Biome> centerBiomes;

    private final CenterArea centerArea;

    @Getter
    private final Map<Biome, List<Biome>> replacements;
    private final Map<Long, SimplexOctaveGenerator> patchNoiseCache = new ConcurrentHashMap<>();

    public ScillaBiomeProvider(List<Biome> centerBiomes, int centerRange, Map<Biome, List<Biome>> replacements) {
        this.centerBiomes = List.copyOf(centerBiomes);
        this.centerArea = new CenterArea(centerRange);
        this.replacements = replacements == null
                ? Map.of()
                : replacements.entrySet().stream()
                        .collect(Collectors.toUnmodifiableMap(Map.Entry::getKey, e -> List.copyOf(e.getValue())));
    }

    public static ScillaBiomeProvider fromConfig(WorldConfig.WorldGeneratorConfig config) {
        return fromConfig(config, ScillaBiomeProvider::resolveBiome);
    }

    static NamespacedKey parseBiomeKey(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        return NamespacedKey.fromString(raw.trim().toLowerCase(Locale.ROOT));
    }

    private static Biome resolveBiome(String raw) {
        NamespacedKey key = parseBiomeKey(raw);
        if (key == null) {
            log.warn("Invalid biome key '{}' in world.yml.", raw);
            return null;
        }
        Biome biome = RegistryAccess.registryAccess().getRegistry(RegistryKey.BIOME).get(key);
        if (biome == null) {
            log.warn("Unknown biome '{}' in world.yml.", raw);
        }
        return biome;
    }

    static ScillaBiomeProvider fromConfig(
            WorldConfig.WorldGeneratorConfig config, Function<String, Biome> resolver) {
        if (config == null || !config.isEnabled()) {
            return null;
        }

        List<Biome> centerBiomes = List.of();
        int centerRange = 0;
        WorldConfig.CenterBiome centerCfg = config.getCenterBiome();
        if (centerCfg != null && centerCfg.isEnabled() && centerCfg.getRange() >= 0) {
            centerBiomes = resolveTargets(centerCfg.getBiome(), null, resolver);
            centerRange = centerCfg.getRange();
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

        if (centerBiomes.isEmpty() && replacements.isEmpty()) {
            return null;
        }

        return new ScillaBiomeProvider(centerBiomes, centerRange, replacements);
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

    static <T> T pickTarget(int x, int z, T fallback, List<T> targets, SimplexOctaveGenerator noise) {
        if (targets == null || targets.isEmpty()) {
            return fallback;
        }
        if (targets.size() == 1 || noise == null) {
            return targets.getFirst();
        }
        double sample = noise.noise(x, z, 0.5, 0.5, true); // [-1.0 .. 1.0]
        double normalized = Math.clamp((sample + 1.0) * 0.5, 0.0, 0.999999);
        return targets.get((int) (normalized * targets.size()));
    }

    /** Picks by the world seed, so a world keeps the same center biome after a restart. */
    static <T> T pickCenter(long seed, List<T> biomes) {
        return biomes.get(new SplittableRandom(seed ^ CENTER_BIOME_SEED_SALT).nextInt(biomes.size()));
    }

    private boolean isInCenter(WorldInfo worldInfo, int x, int z) {
        return !centerBiomes.isEmpty() && centerArea.contains(worldInfo.getSeed(), x, z);
    }

    @Override
    public Biome getBiome(WorldInfo worldInfo, int x, int y, int z) {
        if (isInCenter(worldInfo, x, z)) {
            return pickCenter(worldInfo.getSeed(), centerBiomes);
        }
        Biome vanilla = worldInfo.vanillaBiomeProvider().getBiome(worldInfo, x, y, z);
        return pickReplacement(worldInfo.getSeed(), x, z, vanilla);
    }

    @Override
    public Biome getBiome(WorldInfo worldInfo, int x, int y, int z, BiomeParameterPoint biomeParameterPoint) {
        if (isInCenter(worldInfo, x, z)) {
            return pickCenter(worldInfo.getSeed(), centerBiomes);
        }
        Biome vanilla = worldInfo.vanillaBiomeProvider().getBiome(worldInfo, x, y, z, biomeParameterPoint);
        return pickReplacement(worldInfo.getSeed(), x, z, vanilla);
    }

    private Biome pickReplacement(long seed, int x, int z, Biome vanilla) {
        List<Biome> targets = replacements.get(vanilla);
        SimplexOctaveGenerator noise = targets != null && targets.size() > 1 ? getPatchNoise(seed) : null;
        return pickTarget(x, z, vanilla, targets, noise);
    }

    private SimplexOctaveGenerator getPatchNoise(long seed) {
        return patchNoiseCache.computeIfAbsent(
                seed, s -> CenterArea.createNoise(s ^ BIOME_PATCH_SEED_SALT, 2, BIOME_PATCH_SCALE));
    }

    static boolean isOverworldBiome(String biomeKey) {
        return biomeKey != null
                && !"custom".equals(biomeKey)
                && !NETHER_BIOME_KEYS.contains(biomeKey)
                && !END_AND_VOID_BIOME_KEYS.contains(biomeKey);
    }

    @Override
    public List<Biome> getBiomes(WorldInfo worldInfo) {
        // Avoid calling worldInfo.vanillaBiomeProvider() here: Paper invokes getBiomes()
        // during ServerChunkCache.<init> before ServerLevel.chunkSource is assigned.
        Set<Biome> biomes = new LinkedHashSet<>();
        Registry<Biome> registry = RegistryAccess.registryAccess().getRegistry(RegistryKey.BIOME);
        for (Biome biome : registry) {
            if (isOverworldBiome(biome.getKey().getKey())) {
                List<Biome> targets = replacements.get(biome);
                if (targets != null && !targets.isEmpty()) {
                    biomes.addAll(targets);
                } else {
                    biomes.add(biome);
                }
            }
        }
        biomes.addAll(centerBiomes);
        return List.copyOf(biomes);
    }
}
