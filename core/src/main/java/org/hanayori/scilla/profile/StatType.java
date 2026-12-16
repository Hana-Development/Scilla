package org.hanayori.scilla.profile;

import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Tracked player statistic categories.
 */
public enum StatType {
    ELO(Material.EXPERIENCE_BOTTLE),
    WINS(Material.NETHER_STAR),
    KILLS(Material.IRON_SWORD),
    DEATHS(Material.SKELETON_SKULL),
    GAME_PLAYED(Material.CHEST),
    TOTAL_DAMAGE(Material.REDSTONE),
    DIAMOND_MINED(Material.DIAMOND_ORE);

    private static final Map<String, StatType> BY_DATA = new HashMap<>();

    static {
        for (StatType type : values()) {
            BY_DATA.put(type.getData(), type);
        }
    }

    private final Material material;

    StatType(Material material) {
        this.material = material;
    }

    /**
     * @return the icon material representing this stat type in menus
     */
    public @NotNull Material getMaterial() {
        return this.material;
    }

    /**
     * Looks up a {@link StatType} by its lowercase storage key (e.g. {@code "kills"}).
     *
     * @param data the key to look up
     * @return the matching {@link StatType}, or {@code null} if unknown
     */
    public static @Nullable StatType get(@Nullable String data) {
        if (data == null) {
            return null;
        }
        return BY_DATA.get(data.toLowerCase(Locale.ROOT));
    }

    /**
     * @return the lowercase storage key for this stat type
     */
    public @NotNull String getData() {
        return this.name().toLowerCase(Locale.ROOT);
    }
}
