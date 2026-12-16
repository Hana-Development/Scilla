package org.hanayori.scilla.manager.world;

import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.block.Biome;

import java.util.Locale;

@UtilityClass
@Slf4j
public class BiomeResolver {

    public NamespacedKey parseKey(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String normalized = raw.trim().toLowerCase(Locale.ROOT);
        return NamespacedKey.fromString(normalized);
    }

    public Biome resolve(String raw) {
        NamespacedKey key = parseKey(raw);
        if (key == null) {
            log.warn("Invalid biome key '{}' in world.yml.", raw);
            return null;
        }
        Registry<Biome> registry = RegistryAccess.registryAccess().getRegistry(RegistryKey.BIOME);
        Biome biome = registry.get(key);
        if (biome == null) {
            log.warn("Unknown biome '{}' in world.yml.", raw);
        }
        return biome;
    }
}
