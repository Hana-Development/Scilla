package org.hanayori.scilla.provider.menus;

import net.kyori.adventure.text.Component;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.hanayori.aster.menu.Button;
import org.hanayori.aster.menu.Menu;
import org.hanayori.aster.menu.MenuView;
import org.hanayori.aster.util.text.TextUtil;
import org.hanayori.scilla.utils.PlayerUtils;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public abstract class ScillaMenu extends Menu {

    public abstract Component getTitle(Player player);

    public abstract int getRows(Player player);

    public abstract Map<Integer, MenuItem> getButtons(Player player, MenuView view);

    public boolean isFilled(Player player) {
        return true;
    }

    @Override
    public void onOpen(@NotNull MenuView view, @NotNull Player player) {
        view.title(TextUtil.toMiniMessage(getTitle(player)))
                .rows(getRows(player))
                .cancelAllInteractions();
    }

    @Override
    public void render(@NotNull MenuView view, @NotNull Player player) {
        getButtons(player, view).forEach((slot, menuItem) -> view.set(slot, menuItem.build()));

        if (isFilled(player)) {
            view.fill(Button.filled().item());
        }
    }

    public void playClick(Player player) {
        PlayerUtils.playSound(player, Sound.BLOCK_WOODEN_BUTTON_CLICK_ON, Sound.UI_BUTTON_CLICK);
    }
}
