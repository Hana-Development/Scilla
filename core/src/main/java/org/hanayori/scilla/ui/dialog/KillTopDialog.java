package org.hanayori.scilla.ui.dialog;

import lombok.experimental.UtilityClass;
import net.kyori.adventure.audience.Audience;
import org.hanayori.aster.dialog.DialogBuilder;
import org.hanayori.aster.dialog.line.DialogLine;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

@UtilityClass
public class KillTopDialog {

    private static final int MAX_ENTRIES = 10;

    public record Entry(@Nullable String name, int kills, boolean alive) {}

    public void open(@NotNull Audience audience, @NotNull List<Entry> topList) {
        DialogBuilder builder = DialogBuilder.of("<#74D2ED>Kill Top");
        for (String line : formatLines(topList)) {
            builder.line(DialogLine.of(line));
        }
        builder.button("<red>Close");
        audience.showDialog(builder.build());
    }

    @NotNull List<String> formatLines(@NotNull List<Entry> topList) {
        List<String> lines = new ArrayList<>(MAX_ENTRIES);

        for (int i = 0; i < MAX_ENTRIES; i++) {
            int rank = i + 1;

            String rankColor = switch (rank) {
                case 1 -> "<#FFD700>";
                case 2 -> "<#C0C0C0>";
                case 3 -> "<#CD7F32>";
                default -> "<#41C3E0>";
            };

            String entry;
            if (i < topList.size()) {
                Entry player = topList.get(i);
                String name = player.name() != null ? player.name() : "Unknown";
                String nameColor = player.alive() ? "<green>" : "<red>";
                entry = "<head:" + name + "> " + nameColor + name + " <gray>- <white>" + String.format("%,d", player.kills());
            } else {
                entry = "<head:entity/player/slim/alex> <gray>--- <dark_gray>- <gray>---";
            }
            lines.add(rankColor + "#" + rank + "<reset> " + entry + " Kills");
        }

        return lines;
    }
}
