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
import org.hanayori.scilla.provider.menus.staff.SettingsMenu;
import org.hanayori.scilla.utils.Permission;
import org.hanayori.scilla.utils.Utilities;

import java.util.HashMap;
import java.util.Map;

public class BorderVisualMenu extends ScillaMenu {

    private static final int SLOT_GLASS_BORDER = 11;
    private static final int SLOT_BEDROCK_BORDER = 13;
    private static final int SLOT_WORLD_BORDER = 15;
    private static final int SLOT_BACK = 22;

    @Inject
    private BorderService borderService;

    @Override
    public Component getTitle(Player player) {
        return Component.text("Border Visual");
    }

    @Override
    public int getRows(Player player) {
        return 3;
    }

    @Override
    public Map<Integer, MenuItem> getButtons(Player player, MenuView view) {
        Map<Integer, MenuItem> buttons = new HashMap<>();

        Material glassIcon = borderService.getVisualBorderBlock() == Material.AIR
                ? Material.RED_STAINED_GLASS
                : borderService.getVisualBorderBlock();
        buttons.put(
                SLOT_GLASS_BORDER,
                MenuItem.of(
                        ItemBuilder.of(glassIcon)
                                .name("<red>Glass Border")
                                .lore(
                                        " ",
                                        "<gray>Status: " + statusText(borderService.isGlassBorderEnabled()),
                                        "<gray>Block: <white>"
                                                + Utilities.getFormattedName(borderService
                                                        .getVisualBorderBlock()
                                                        .name()),
                                        " ",
                                        "<gray>Click to configure Glass Border.",
                                        " ")
                                .build(),
                        (clickedPlayer, clickType) -> {
                            if (!clickedPlayer.hasPermission(Permission.HOST_PERMISSION)) return;
                            playClick(clickedPlayer);
                            new GlassBorderMenu().open(clickedPlayer);
                        }));

        buttons.put(
                SLOT_BEDROCK_BORDER,
                MenuItem.of(
                        ItemBuilder.of(borderService.getBorderBlock())
                                .name("<dark_gray>Bedrock Border")
                                .lore(
                                        " ",
                                        "<gray>Status: " + statusText(borderService.isBedrockBorderEnabled()),
                                        "<gray>Block: <white>"
                                                + Utilities.getFormattedName(borderService
                                                        .getBorderBlock()
                                                        .name()),
                                        "<gray>Height: <white>" + borderService.getBorderHeight(),
                                        " ",
                                        "<gray>Click to configure Bedrock Border.",
                                        " ")
                                .build(),
                        (clickedPlayer, clickType) -> {
                            if (!clickedPlayer.hasPermission(Permission.HOST_PERMISSION)) return;
                            playClick(clickedPlayer);
                            new BedrockBorderMenu().open(clickedPlayer);
                        }));

        buttons.put(
                SLOT_WORLD_BORDER,
                MenuItem.of(
                        ItemBuilder.of(Material.BEACON)
                                .name("<aqua>Visual Border")
                                .lore(
                                        " ",
                                        "<gray>Status: " + statusText(borderService.isWorldBorderEnabled()),
                                        "<gray>Damage: <white>" + borderService.getWorldBorderDamage(),
                                        "<gray>Damage Buffer: <white>" + borderService.getWorldBorderDamageBuffer(),
                                        " ",
                                        "<gray>Click to configure Visual Border.",
                                        " ")
                                .build(),
                        (clickedPlayer, clickType) -> {
                            if (!clickedPlayer.hasPermission(Permission.HOST_PERMISSION)) return;
                            playClick(clickedPlayer);
                            new WorldBorderMenu().open(clickedPlayer);
                        }));

        buttons.put(
                SLOT_BACK,
                MenuItem.of(ItemBuilder.of(Material.ARROW).name("<red>Back").build(), (clickedPlayer, clickType) -> {
                    playClick(clickedPlayer);
                    new SettingsMenu().open(clickedPlayer);
                }));

        return buttons;
    }

    private String statusText(boolean enabled) {
        return enabled ? "<green>Enabled" : "<red>Disabled";
    }
}
