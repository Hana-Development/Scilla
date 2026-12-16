package org.hanayori.scilla.provider.menus.staff;

import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.hanayori.aster.component.Inject;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.aster.menu.MenuView;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.game.registry.GameRegistry;
import org.hanayori.scilla.provider.menus.MenuItem;
import org.hanayori.scilla.provider.menus.ScillaPaginatedMenu;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.Permission;
import org.hanayori.scilla.utils.PlayerUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class WhitelistMenu extends ScillaPaginatedMenu {

    @Inject
    private GameService gameService;

    @Override
    public Component getTitle(Player player) {
        return Component.text("Whitelisted Players");
    }

    @Override
    public int getRows(Player player) {
        return 5;
    }

    @Override
    public List<MenuItem> getButtons(Player player, MenuView view) {
        List<MenuItem> buttons = new ArrayList<>();

        GameRegistry registry = gameService.getRegistry();

        if (registry.getWhitelistPlayers().isEmpty()) {
            buttons.add(MenuItem.of(ItemBuilder.of(Material.BARRIER)
                    .name("<red>No players whitelisted")
                    .lore("<gray>Use <aqua>/whitelist add <player> <gray>to add one.")
                    .build()));
            return buttons;
        }

        for (String whitelisted : new ArrayList<>(registry.getWhitelistPlayers())) {
            buttons.add(MenuItem.of(
                    ItemBuilder.ofSkull(whitelisted)
                            .name("<aqua>" + whitelisted)
                            .lore(" ", "<gray>Click to remove this", "<gray>player from whitelist.", " ")
                            .build(),
                    (clickedPlayer, clickType) -> {
                        if (!clickedPlayer.hasPermission(Permission.HOST_PERMISSION)) return;

                        registry.getWhitelistPlayers().remove(whitelisted);
                        PlayerUtils.playSound(clickedPlayer, Sound.BLOCK_ANVIL_BREAK, Sound.UI_BUTTON_CLICK);
                        clickedPlayer.sendRichMessage(Message.WHITELIST_REMOVE.replace("<player>", whitelisted));

                        open(clickedPlayer);
                    }));
        }

        return buttons;
    }

    @Override
    public Map<Integer, MenuItem> getBorderButtons(Player player, MenuView view) {
        return Map.of();
    }
}
