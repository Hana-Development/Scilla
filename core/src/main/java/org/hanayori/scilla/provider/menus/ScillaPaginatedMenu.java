package org.hanayori.scilla.provider.menus;

import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.aster.menu.Button;
import org.hanayori.aster.menu.Menu;
import org.hanayori.aster.menu.MenuView;
import org.hanayori.aster.util.text.TextUtil;
import org.hanayori.scilla.utils.PlayerUtils;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;

public abstract class ScillaPaginatedMenu extends Menu {

    private static final ItemStack PREVIOUS_PAGE_ITEM = ItemBuilder.of(Material.ARROW)
            .name("<green>Previous Page")
            .lore(" ", "<gray>Click to go to previous page.", " ")
            .build();
    private static final ItemStack NEXT_PAGE_ITEM = ItemBuilder.of(Material.ARROW)
            .name("<green>Next Page")
            .lore(" ", "<gray>Click to go to next page.", " ")
            .build();

    private int initialPage;

    public abstract Component getTitle(Player player);

    public abstract int getRows(Player player);

    public abstract List<MenuItem> getButtons(Player player, MenuView view);

    public abstract Map<Integer, MenuItem> getBorderButtons(Player player, MenuView view);

    public boolean isFilled(Player player) {
        return true;
    }

    public void open(Player player, int page) {
        this.initialPage = Math.max(0, page);
        super.open(player);
    }

    @Override
    public void onOpen(@NotNull MenuView view, @NotNull Player player) {
        int rows = getRows(player);
        String[] layout = new String[rows];
        layout[0] = "#########";
        for (int r = 1; r < rows - 1; r++) {
            layout[r] = "#iiiiiii#";
        }
        layout[rows - 1] = "#########";

        view.title(TextUtil.toMiniMessage(getTitle(player)))
                .rows(rows)
                .layout(layout)
                .cancelAllInteractions();
    }

    @Override
    public void render(@NotNull MenuView view, @NotNull Player player) {
        if (isFilled(player)) {
            view.set('#', Button.filled());
        }

        List<Button> pageButtons = getButtons(player, view).stream()
                .map(MenuItem::build)
                .toList();
        view.pages('i', pageButtons);

        if (initialPage > 0) {
            int maxPage = Math.max(0, view.pageCount() - 1);
            view.page(Math.min(initialPage, maxPage));
        }

        getBorderButtons(player, view).forEach((slot, menuItem) -> view.set(slot, menuItem.build()));

        if (view.pageCount() > 1) {
            view.set(0, Button.previousPage(PREVIOUS_PAGE_ITEM));
            view.set(8, Button.nextPage(NEXT_PAGE_ITEM));
        }
    }

    public void playClick(Player player) {
        PlayerUtils.playSound(player, Sound.BLOCK_WOODEN_BUTTON_CLICK_ON, Sound.UI_BUTTON_CLICK);
    }
}
