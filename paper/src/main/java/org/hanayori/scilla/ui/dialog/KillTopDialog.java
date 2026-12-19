package org.hanayori.scilla.ui.dialog;

import lombok.experimental.UtilityClass;
import net.kyori.adventure.audience.Audience;
import org.hanayori.aster.dialog.DialogBuilder;
import org.hanayori.aster.dialog.line.DialogLine;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

@UtilityClass
public class KillTopDialog {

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
        List<LeaderboardDialog.RankEntry> entries = topList.stream()
                .map(entry -> new LeaderboardDialog.RankEntry(
                        entry.name(),
                        entry.alive() ? "<green>" : "<red>",
                        entry.kills()))
                .toList();
        return LeaderboardDialog.formatRankedLines(entries, "Kills");
    }
}
