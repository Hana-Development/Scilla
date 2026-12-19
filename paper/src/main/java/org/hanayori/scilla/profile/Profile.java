package org.hanayori.scilla.profile;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;

@Data
@NoArgsConstructor
public class Profile {

    private UUID uniqueId;
    private String name;
    private Map<StatType, Stats> statsMap = defaultStats();

    public Profile(UUID uniqueId, String name) {
        this.uniqueId = uniqueId;
        this.name = name;
    }

    public Stats getStats(StatType statType) {
        if (this.statsMap == null) {
            this.statsMap = defaultStats();
        }
        return this.statsMap.computeIfAbsent(statType, Profile::defaultStat);
    }

    private static Map<StatType, Stats> defaultStats() {
        Map<StatType, Stats> map = new EnumMap<>(StatType.class);
        for (StatType type : StatType.values()) {
            map.put(type, defaultStat(type));
        }
        return map;
    }

    private static Stats defaultStat(StatType type) {
        return type == StatType.ELO ? new Stats(1000) : new Stats();
    }
}
