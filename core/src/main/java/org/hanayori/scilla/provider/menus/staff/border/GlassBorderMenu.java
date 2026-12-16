package org.hanayori.scilla.provider.menus.staff.border;

import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.hanayori.aster.component.Inject;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.aster.menu.MenuView;
import org.hanayori.scilla.manager.border.BorderService;
import org.hanayori.scilla.provider.menus.MenuItem;
import org.hanayori.scilla.provider.menus.ScillaMenu;
import org.hanayori.scilla.utils.Permission;
import org.hanayori.scilla.utils.Utilities;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GlassBorderMenu extends ScillaMenu {

    private static final int SLOT_TOGGLE = 11;
    private static final int SLOT_BLOCK_TYPE = 15;
    private static final int SLOT_BACK = 22;

    private static final List<Material> GLASS_MATERIALS = List.of(
            Material.RED_STAINED_GLASS,
            Material.ORANGE_STAINED_GLASS,
            Material.YELLOW_STAINED_GLASS,
            Material.LIME_STAINED_GLASS,
            Material.LIGHT_BLUE_STAINED_GLASS,
            Material.BLUE_STAINED_GLASS,
            Material.PURPLE_STAINED_GLASS,
            Material.WHITE_STAINED_GLASS,
            Material.GLASS);

    @Inject
    private BorderService borderService;

    @Override
    public Component getTitle(Player player) {
        return Component.text("Glass Border");
    }

    @Override
    public int getRows(Player player) {
        return 3;
    }

    @Override
    public Map<Integer, MenuItem> getButtons(Player player, MenuView view) {
        Map<Integer, MenuItem> buttons = new HashMap<>();

        boolean enabled = borderService.isGlassBorderEnabled();
        buttons.put(
                SLOT_TOGGLE,
                MenuItem.of(
                        ItemBuilder.of(enabled ? Material.LIME_DYE : Material.GRAY_DYE)
                                .name("<red>Glass Border")
                                .lore(
                                        " ",
                                        enabled ? "<yellow>» <green>Enabled" : "<green>  Enabled",
                                        enabled ? "<red>  Disabled" : "<yellow>» <red>Disabled",
                                        " ")
                                .build(),
                        (clickedPlayer, clickType) -> {
                            if (!clickedPlayer.hasPermission(Permission.HOST_PERMISSION)) return;
                            playClick(clickedPlayer);
                            borderService.setGlassBorderEnabled(!enabled);
                            open(clickedPlayer);
                        }));

        Material currentBlock = borderService.getVisualBorderBlock();
        Material icon = currentBlock == Material.AIR ? Material.RED_STAINED_GLASS : currentBlock;
        buttons.put(
                SLOT_BLOCK_TYPE,
                MenuItem.of(
                        ItemBuilder.of(icon)
                                .name("<yellow>Block Type")
                                .lore(
                                        " ",
                                        "<gray>Current: <white>" + Utilities.getFormattedName(currentBlock.name()),
                                        " ",
                                        "<gray>Left-click for next block.",
                                        "<gray>Right-click for previous block.",
                                        " ")
                                .build(),
                        (clickedPlayer, clickType) -> {
                            if (!clickedPlayer.hasPermission(Permission.HOST_PERMISSION)) return;
                            playClick(clickedPlayer);
                            int index = GLASS_MATERIALS.indexOf(currentBlock);
                            int step = clickType.isRightClick() ? -1 : 1;
                            int next = index < 0 ? 0 : (index + step + GLASS_MATERIALS.size()) % GLASS_MATERIALS.size();
                            borderService.setVisualBorderBlock(GLASS_MATERIALS.get(next));
                            open(clickedPlayer);
                        }));

        buttons.put(
                SLOT_BACK,
                MenuItem.of(ItemBuilder.of(Material.ARROW).name("<red>Back").build(), (clickedPlayer, clickType) -> {
                    playClick(clickedPlayer);
                    new BorderVisualMenu().open(clickedPlayer);
                }));

        return buttons;
    }
}
