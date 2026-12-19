package org.hanayori.scilla.config.impl;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.Display;
import org.hanayori.aster.component.Service;
import org.hanayori.aster.config.Comment;
import org.hanayori.aster.config.ConfigFile;
import org.hanayori.aster.util.position.Position;
import org.hanayori.scilla.profile.StatType;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Getter
@Setter
@Service
public final class LeaderboardConfig extends ConfigFile {

    @Comment("Customization settings for leaderboard holograms.")
    private HologramSettings hologram = new HologramSettings();

    @Comment("Saved leaderboard hologram positions (managed via /uhcholo).")
    private Map<StatType, Position> locations = new LinkedHashMap<>();

    public LeaderboardConfig() {
        super("leaderboard");
    }

    @Getter
    @Setter
    public static class HologramSettings {

        @Comment({
            "Lines displayed on each leaderboard hologram.",
            "Placeholders: <leaderboard> (display name), <entries> (formatted player lines)"
        })
        private List<String> lines = List.of(
                "<aqua><leaderboard>",
                "",
                "<entries>");

        @Comment("Format for each player entry. Placeholders: <place>, <player>, <value>")
        private String entryFormat = "<blue><place> <white><head:<player>> <yellow><player><gray> - <aqua><value>";

        @Comment("Billboard mode for the hologram display (FIXED, VERTICAL, HORIZONTAL, CENTER).")
        private Display.Billboard billboard = Display.Billboard.CENTER;

        @Comment("Maximum view distance in blocks for the hologram.")
        private int viewDistance = 48;

        @Comment("Whether to render a drop shadow behind hologram text.")
        private boolean textShadow = false;

        @Comment("Whether the hologram text can be seen through blocks.")
        private boolean seeThrough = false;
    }
}
