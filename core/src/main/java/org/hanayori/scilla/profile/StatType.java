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
    ELO("ELO", "ELO", Material.EXPERIENCE_BOTTLE),
    WINS("Wins", "Wins", Material.NETHER_STAR),
    KILLS("Kills", "Kills", Material.IRON_SWORD),
    DEATHS("Deaths", "Deaths", Material.SKELETON_SKULL),
    GAME_PLAYED("Game Played", "Games", Material.CHEST),
    TOTAL_DAMAGE("Total Damage", "Damage", Material.REDSTONE),
    DIAMOND_MINED("Diamond Mined", "Diamonds", Material.DIAMOND_ORE);

    private static final Map<String, StatType> BY_DATA = new HashMap<>();

    static {
        for (StatType type : values()) {
            BY_DATA.put(type.getData(), type);
        }
    }

    private final String displayName;
    private final String unit;
    private final Material material;

    StatType(String displayName, String unit, Material material) {
        this.displayName = displayName;
        this.unit = unit;
        this.material = material;
    }

    /**
     * @return the human-readable display name for this stat type
     */
    public @NotNull String getDisplayName() {
        return this.displayName;
    }

    /**
     * @return the unit label shown next to values on leaderboards
     */
    public @NotNull String getUnit() {
        return this.unit;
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
