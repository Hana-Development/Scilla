package org.hanayori.scilla.ui.dialog;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class KillTopDialogTest {

    @Test
    void formatsRankedEntriesWithAliveDeadColorsAndEmptyPlaceholders() {
        List<KillTopDialog.Entry> entries = List.of(
                new KillTopDialog.Entry("Alice", 7, true),
                new KillTopDialog.Entry("Bob", 4, false),
                new KillTopDialog.Entry(null, 2, true),
                new KillTopDialog.Entry("Dave", 1, false));

        List<String> lines = KillTopDialog.formatLines(entries);

        assertEquals(10, lines.size());
        assertEquals("<#FFD700>#1<reset> <head:Alice> <green>Alice <gray>- <white>7 Kills", lines.get(0));
        assertEquals("<#C0C0C0>#2<reset> <head:Bob> <red>Bob <gray>- <white>4 Kills", lines.get(1));
        assertEquals(
                "<#CD7F32>#3<reset> <head:entity/player/slim/alex> <green>Unknown <gray>- <white>2 Kills",
                lines.get(2));
        assertEquals("<#41C3E0>#4<reset> <head:Dave> <red>Dave <gray>- <white>1 Kills", lines.get(3));
        assertEquals(
                "<#41C3E0>#5<reset> <head:entity/player/slim/alex> <gray>--- <dark_gray>- <gray>--- Kills",
                lines.get(4));
        assertEquals(
                "<#41C3E0>#10<reset> <head:entity/player/slim/alex> <gray>--- <dark_gray>- <gray>--- Kills",
                lines.get(9));
    }

    @Test
    void formatsEmptyListAsTenPlaceholderLines() {
        List<String> lines = KillTopDialog.formatLines(List.of());

        assertEquals(10, lines.size());
        assertEquals(
                "<#FFD700>#1<reset> <head:entity/player/slim/alex> <gray>--- <dark_gray>- <gray>--- Kills",
                lines.get(0));
        assertEquals(
                "<#41C3E0>#10<reset> <head:entity/player/slim/alex> <gray>--- <dark_gray>- <gray>--- Kills",
                lines.get(9));
    }
}
