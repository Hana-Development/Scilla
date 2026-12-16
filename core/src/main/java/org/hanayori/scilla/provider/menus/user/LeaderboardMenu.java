package org.hanayori.scilla.provider.menus.user;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.hanayori.aster.component.Inject;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.aster.menu.MenuView;
import org.hanayori.scilla.profile.StatType;
import org.hanayori.scilla.manager.leaderboard.Leaderboard;
import org.hanayori.scilla.manager.leaderboard.LeaderboardService;
import org.hanayori.scilla.provider.menus.MenuItem;
import org.hanayori.scilla.provider.menus.ScillaPaginatedMenu;
import org.hanayori.scilla.profile.ProfileService;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.Utilities;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class LeaderboardMenu extends ScillaPaginatedMenu {

    @Inject
    private LeaderboardService leaderboardService;

    @Inject
    private ProfileService profileService;

    @Override
    public Component getTitle(Player player) {
        return Component.text("Leaderboard");
    }

    @Override
    public int getRows(Player player) {
        return 3;
    }

    @Override
    public List<MenuItem> getButtons(Player player, MenuView view) {
        List<MenuItem> buttons = new ArrayList<>();

        for (StatType statType : StatType.values()) {
            buttons.add(MenuItem.of(ItemBuilder.of(statType.getMaterial())
                    .name("<aqua>" + Utilities.getFormattedName(statType.name()))
                    .lore(buildLore(statType))
                    .build()));
        }

        return buttons;
    }

    @Override
    public Map<Integer, MenuItem> getBorderButtons(Player player, MenuView view) {
        return Map.of(
                4,
                MenuItem.of(
                        ItemBuilder.ofSkull(player.getName())
                                .name("<yellow>Your Stats")
                                .lore("<gray>Click to view your stats!")
                                .build(),
                        (clickedPlayer, clickType) -> {
                            new StatsMenu(profileService.getProfile(clickedPlayer.getUniqueId())).open(clickedPlayer);
                            playClick(clickedPlayer);
                        }));
    }

    private List<String> buildLore(StatType statType) {
        List<String> lore = new ArrayList<>();
        lore.add(Message.MENU_BAR);

        Leaderboard leaderboard = leaderboardService.getLeaderboardMap().get(statType);
        if (leaderboard != null) {
            leaderboard
                    .getPlayers()
                    .forEach((place, player) ->
                            lore.add("<blue>#" + place + " <yellow>" + player.getName() + " <gray>- <aqua>" + player.getValue()));
        } else {
            lore.add("<red>No data available.");
        }

        lore.add(Message.MENU_BAR);
        return lore;
    }
}
