package org.hanayori.scilla.provider.menus.user;

import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.hanayori.aster.component.Inject;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.aster.menu.MenuView;
import org.hanayori.scilla.config.impl.MainConfig;
import org.hanayori.scilla.kit.Kit;
import org.hanayori.scilla.kit.KitService;
import org.hanayori.scilla.provider.menus.MenuItem;
import org.hanayori.scilla.provider.menus.ScillaPaginatedMenu;
import org.hanayori.scilla.utils.Message;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class KitMenu extends ScillaPaginatedMenu {

    @Inject
    private KitService kitService;

    @Inject
    private MainConfig mainConfig;

    @Override
    public Component getTitle(Player player) {
        return Component.text("Kits");
    }

    @Override
    public int getRows(Player player) {
        return 5;
    }

    @Override
    public List<MenuItem> getButtons(Player player, MenuView view) {
        List<MenuItem> buttons = new ArrayList<>();
        kitService.getKits().forEach((id, kit) -> {
            boolean isDefault = mainConfig.getKit().getDefaultKit() == id;

            buttons.add(MenuItem.of(
                    ItemBuilder.of(Material.PAPER)
                            .name("<yellow><bold>Kit #" + id)
                            .lore(
                                    Message.MENU_BAR,
                                    "<yellow>Kit ID: <white>" + id,
                                    "<yellow>Default Kit: <white>" + isDefault,
                                    " ",
                                    "<gray>Click to preview the kit.",
                                    "<gray>Shift-click to delete the kit.",
                                    Message.MENU_BAR)
                            .build(),
                    (clickedPlayer, clickType) -> {
                        if (clickType.isShiftClick()) {
                            kitService.getKits().remove(id);
                            clickedPlayer.sendRichMessage("<red>Removed Kit #" + id);
                        } else {
                            clickedPlayer.closeInventory();
                            clickedPlayer.getInventory().setArmorContents(kit.getArmors());
                            clickedPlayer.getInventory().setContents(kit.getItems());
                            clickedPlayer.sendRichMessage("<green>Set your items to Kit #" + id);
                        }
                    }));
        });

        return buttons;
    }

    @Override
    public Map<Integer, MenuItem> getBorderButtons(Player player, MenuView view) {
        return Map.of(
                39,
                MenuItem.of(
                        ItemBuilder.of(Material.EMERALD_BLOCK)
                                .name("<green>Create Kit")
                                .build(),
                        (clickedPlayer, clickType) -> {
                            int id = kitService.findAvailableId(kitService.getKits());
                            Kit kit = new Kit(
                                    clickedPlayer.getInventory().getArmorContents(),
                                    clickedPlayer.getInventory().getContents());
                            kitService.getKits().put(id, kit);
                            clickedPlayer.sendRichMessage("<green>Successfully created a new Kit #" + id);
                        }));
    }
}
