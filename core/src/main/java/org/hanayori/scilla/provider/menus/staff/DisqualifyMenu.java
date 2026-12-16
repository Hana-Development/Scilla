package org.hanayori.scilla.provider.menus.staff;

import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.hanayori.aster.component.Inject;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.aster.menu.MenuView;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.provider.menus.MenuItem;
import org.hanayori.scilla.provider.menus.ScillaPaginatedMenu;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.Permission;
import org.hanayori.scilla.utils.cooldown.CombatLoggerCooldown;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class DisqualifyMenu extends ScillaPaginatedMenu {

    @Inject
    private GameService gameService;

    @Override
    public Component getTitle(Player player) {
        return Component.text("Disqualify Players");
    }

    @Override
    public int getRows(Player player) {
        return 5;
    }

    @Override
    public List<MenuItem> getButtons(Player player, MenuView view) {
        List<MenuItem> buttons = new ArrayList<>();

        gameService.getRegistry().getCombatLoggers().values().stream()
                .filter(Objects::nonNull)
                .forEach(logger -> buttons.add(MenuItem.of(
                        ItemBuilder.ofSkull(logger.getPlayerName())
                                .name("<aqua>" + logger.getPlayerName())
                                .lore(
                                        Message.MENU_BAR,
                                        "<yellow>Duration left <red>"
                                                + ((CombatLoggerCooldown) gameService.getCombatLoggerCooldown())
                                                        .getCooldownTimer(logger),
                                        " ",
                                        "<gray>Shift-Click to disqualify!",
                                        Message.MENU_BAR)
                                .build(),
                        (clickedPlayer, clickType) -> {
                            if (!clickedPlayer.hasPermission(Permission.HOST_PERMISSION)) return;

                            if (clickType.isShiftClick()) {
                                logger.remove();
                                clickedPlayer.sendRichMessage(
                                        "<red>You have disqualified <dark_red>" + logger.getPlayerName());
                                playClick(clickedPlayer);
                                open(clickedPlayer, view.page());
                            }
                        })));

        if (buttons.isEmpty()) {
            buttons.add(MenuItem.of(ItemBuilder.of(Material.BARRIER)
                    .name("<red>No combat loggers found")
                    .lore("<gray>Currently, no players are logged out in combat.")
                    .build()));
        }

        return buttons;
    }

    @Override
    public Map<Integer, MenuItem> getBorderButtons(Player player, MenuView view) {
        return Map.of();
    }
}
