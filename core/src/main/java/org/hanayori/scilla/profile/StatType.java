package org.hanayori.scilla.profile;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Tracked player statistic categories.
 */
@Getter
@RequiredArgsConstructor
public enum StatType {
    ELO("ELO", "ELO"),
    WINS("Wins", "Wins"),
    KILLS("Kills", "Kills"),
    DEATHS("Deaths", "Deaths"),
    GAME_PLAYED("Game Played", "Games"),
    TOTAL_DAMAGE("Total Damage", "Damage"),
    DIAMOND_MINED("Diamond Mined", "Diamonds");

    private static final Map<String, StatType> BY_DATA = new HashMap<>();

    static {
        for (StatType type : values()) {
            BY_DATA.put(type.getData(), type);
        }
    }

    private final @NotNull String displayName;
    private final @NotNull String unit;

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
