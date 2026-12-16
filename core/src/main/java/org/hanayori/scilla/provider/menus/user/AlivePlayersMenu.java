package org.hanayori.scilla.provider.menus.user;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.hanayori.aster.component.Inject;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.aster.menu.MenuView;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.provider.menus.MenuItem;
import org.hanayori.scilla.provider.menus.ScillaPaginatedMenu;
import org.hanayori.scilla.provider.menus.staff.InspectMenu;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.Permission;
import org.hanayori.scilla.utils.PlayerUtils;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class AlivePlayersMenu extends ScillaPaginatedMenu {

    private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("#0.0");

    @Inject
    private GameService gameService;

    @Override
    public Component getTitle(Player player) {
        return Component.text("Alive Players");
    }

    @Override
    public int getRows(Player player) {
        return 4;
    }

    @Override
    public List<MenuItem> getButtons(Player viewer, MenuView view) {
        List<MenuItem> buttons = new ArrayList<>();

        gameService.getRegistry().getAlivePlayers().forEach(uuid -> {
            Player online = Bukkit.getPlayer(uuid);
            if (online == null) return;

            buttons.add(buildPlayerButton(online));
        });

        return buttons;
    }

    private MenuItem buildPlayerButton(Player target) {
        return MenuItem.of(
                ItemBuilder.ofSkull(target.getName())
                        .name("<green>" + target.getName())
                        .lore(
                                Message.MENU_BAR,
                                "<yellow>Health <green>" + DECIMAL_FORMAT.format(target.getHealth()) + "/"
                                        + DECIMAL_FORMAT.format(PlayerUtils.getMaxHealth(target)),
                                "<yellow>Food Level <green>" + target.getFoodLevel() + "/20",
                                "<yellow>Level <green>" + target.getLevel(),
                                " ",
                                "<gray><italic>Left Click to teleport!",
                                Message.MENU_BAR)
                        .build(),
                (player, clickType) -> {
                    if (clickType.isLeftClick()) {
                        player.teleport(target);
                        player.closeInventory();
                    } else if (clickType.isRightClick() && player.hasPermission(Permission.HOST_PERMISSION)) {
                        new InspectMenu(target).open(player);
                    }
                });
    }

    @Override
    public Map<Integer, MenuItem> getBorderButtons(Player player, MenuView view) {
        return Map.of();
    }
}
