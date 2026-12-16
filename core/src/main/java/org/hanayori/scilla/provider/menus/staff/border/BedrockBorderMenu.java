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

public class BedrockBorderMenu extends ScillaMenu {

    private static final int SLOT_TOGGLE = 11;
    private static final int SLOT_BLOCK_TYPE = 13;
    private static final int SLOT_HEIGHT = 15;
    private static final int SLOT_BACK = 22;
    private static final int MAX_HEIGHT = 20;

    private static final List<Material> WALL_MATERIALS = List.of(
            Material.BEDROCK,
            Material.OBSIDIAN,
            Material.BARRIER,
            Material.STONE_BRICKS,
            Material.COBBLESTONE,
            Material.DEEPSLATE_BRICKS,
            Material.BLACK_CONCRETE,
            Material.RED_CONCRETE);

    @Inject
    private BorderService borderService;

    @Override
    public Component getTitle(Player player) {
        return Component.text("Bedrock Border");
    }

    @Override
    public int getRows(Player player) {
        return 3;
    }

    @Override
    public Map<Integer, MenuItem> getButtons(Player player, MenuView view) {
        Map<Integer, MenuItem> buttons = new HashMap<>();

        boolean enabled = borderService.isBedrockBorderEnabled();
        buttons.put(
                SLOT_TOGGLE,
                MenuItem.of(
                        ItemBuilder.of(enabled ? Material.LIME_DYE : Material.GRAY_DYE)
                                .name("<dark_gray>Bedrock Border")
                                .lore(
                                        " ",
                                        enabled ? "<yellow>» <green>Enabled" : "<green>  Enabled",
                                        enabled ? "<red>  Disabled" : "<yellow>» <red>Disabled",
                                        " ")
                                .build(),
                        (clickedPlayer, clickType) -> {
                            if (!clickedPlayer.hasPermission(Permission.HOST_PERMISSION)) return;
                            playClick(clickedPlayer);
                            borderService.setBedrockBorderEnabled(!enabled);
                            open(clickedPlayer);
                        }));

        Material currentBlock = borderService.getBorderBlock();
        buttons.put(
                SLOT_BLOCK_TYPE,
                MenuItem.of(
                        ItemBuilder.of(currentBlock)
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
                            int index = WALL_MATERIALS.indexOf(currentBlock);
                            int step = clickType.isRightClick() ? -1 : 1;
                            int next = index < 0 ? 0 : (index + step + WALL_MATERIALS.size()) % WALL_MATERIALS.size();
                            borderService.setBorderBlock(WALL_MATERIALS.get(next));
                            open(clickedPlayer);
                        }));

        int height = borderService.getBorderHeight();
        buttons.put(
                SLOT_HEIGHT,
                MenuItem.of(
                        ItemBuilder.of(Material.LADDER)
                                .name("<yellow>Wall Height")
                                .lore(
                                        " ",
                                        "<gray>Current: <white>" + height,
                                        " ",
                                        "<gray>Left-click to increase (+1).",
                                        "<gray>Right-click to decrease (-1).",
                                        " ")
                                .build(),
                        (clickedPlayer, clickType) -> {
                            if (!clickedPlayer.hasPermission(Permission.HOST_PERMISSION)) return;
                            playClick(clickedPlayer);
                            int updated = Math.clamp(height + (clickType.isRightClick() ? -1 : 1), 1, MAX_HEIGHT);
                            borderService.setBorderHeight(updated);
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
