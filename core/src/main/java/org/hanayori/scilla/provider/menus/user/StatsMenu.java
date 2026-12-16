package org.hanayori.scilla.provider.menus.user;

import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.aster.menu.MenuView;
import org.hanayori.scilla.profile.Profile;
import org.hanayori.scilla.profile.StatType;
import org.hanayori.scilla.profile.Stats;
import org.hanayori.scilla.provider.menus.MenuItem;
import org.hanayori.scilla.provider.menus.ScillaMenu;

import java.util.Map;

@RequiredArgsConstructor
public class StatsMenu extends ScillaMenu {

    private final Profile profile;

    @Override
    public Component getTitle(Player player) {
        return Component.text(profile.getName() + "'s Stats");
    }

    @Override
    public int getRows(Player player) {
        return 3;
    }

    @Override
    public Map<Integer, MenuItem> getButtons(Player player, MenuView view) {
        return Map.of(
                13,
                MenuItem.of(ItemBuilder.of(Material.GOLDEN_APPLE)
                        .name("<gold><bold>UHC")
                        .lore(
                                " ",
                                "<aqua>Game Played<gray>: <white>"
                                        + profile.getStats(StatType.GAME_PLAYED).getAmount(),
                                " ",
                                "<aqua>ELO<gray>: <white>" + profile.getStats(StatType.ELO).getAmount(),
                                "<aqua>Wins<gray>: <white>" + profile.getStats(StatType.WINS).getAmount(),
                                " ",
                                "<aqua>Kills<gray>: <white>"
                                        + profile.getStats(StatType.KILLS).getAmount(),
                                "<aqua>Deaths<gray>: <white>"
                                        + profile.getStats(StatType.DEATHS).getAmount(),
                                "<aqua>K/D<gray>: <white>" + getKillDeathRatio(),
                                " ",
                                "<aqua>Diamond<gray>: <white>"
                                        + profile.getStats(StatType.DIAMOND_MINED)
                                                .getAmount())
                        .build()));
    }

    private String getKillDeathRatio() {
        Stats kills = profile.getStats(StatType.KILLS);
        Stats deaths = profile.getStats(StatType.DEATHS);
        if (deaths.getAmount() == 0) {
            return kills.getAmount() + ".0";
        }

        double kd = (double) kills.getAmount() / deaths.getAmount();
        return String.format("%.1f", kd);
    }
}
