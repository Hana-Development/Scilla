package org.hanayori.scilla.provider.dialogs;

import lombok.experimental.UtilityClass;
import net.kyori.adventure.audience.Audience;
import org.hanayori.aster.dialog.DialogBuilder;
import org.hanayori.scilla.profile.Profile;
import org.hanayori.scilla.profile.StatType;
import org.hanayori.scilla.profile.Stats;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

@UtilityClass
public class StatsDialog {

    public void open(@NotNull Audience audience, @NotNull Profile profile) {
        open(audience, profile, null);
    }

    /**
     * @param back reopened by the Back button and ESC, or {@code null} to show a Close button
     */
    public void open(@NotNull Audience audience, @NotNull Profile profile, @Nullable Consumer<Audience> back) {
        String name = profile.getName() != null ? profile.getName() : "Unknown";

        DialogBuilder builder = DialogBuilder.of("<#74D2ED>" + name + "'s Stats")
                .line("<head:" + name + "> <white>" + name)
                .line(
                        "<gray>ELO<dark_gray>: <#B8ECFA>" + format(profile.getStats(StatType.ELO).getAmount()),
                        "<gray>Wins<dark_gray>: <#B8ECFA>" + format(profile.getStats(StatType.WINS).getAmount()),
                        "<gray>Game Played<dark_gray>: <#B8ECFA>" + format(profile.getStats(StatType.GAME_PLAYED).getAmount()),
                        "<gray>Kills<dark_gray>: <#B8ECFA>" + format(profile.getStats(StatType.KILLS).getAmount()),
                        "<gray>Deaths<dark_gray>: <#B8ECFA>" + format(profile.getStats(StatType.DEATHS).getAmount()),
                        "<gray>K/D<dark_gray>: <#B8ECFA>" + getKillDeathRatio(profile),
                        "<gray>Total Damage<dark_gray>: <#B8ECFA>" + format(profile.getStats(StatType.TOTAL_DAMAGE).getAmount()),
                        "<gray>Diamond Mined<dark_gray>: <#B8ECFA>" + format(profile.getStats(StatType.DIAMOND_MINED).getAmount())
                );

        // Sole button becomes the notice's exit action, so ESC triggers it too
        if (back != null) {
            builder.button("<red>Back", back::accept);
        } else {
            builder.button("<red>Close");
        }

        audience.showDialog(builder.build());
    }

    private String format(int value) {
        return String.format("%,d", value);
    }

    private String getKillDeathRatio(Profile profile) {
        Stats kills = profile.getStats(StatType.KILLS);
        Stats deaths = profile.getStats(StatType.DEATHS);
        if (deaths.getAmount() == 0) {
            return kills.getAmount() + ".0";
        }

        double kd = (double) kills.getAmount() / deaths.getAmount();
        return String.format("%.1f", kd);
    }
}
