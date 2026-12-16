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

import java.util.HashMap;
import java.util.Map;

public class WorldBorderMenu extends ScillaMenu {

    private static final int SLOT_TOGGLE = 11;
    private static final int SLOT_DAMAGE = 13;
    private static final int SLOT_BUFFER = 15;
    private static final int SLOT_BACK = 22;

    @Inject
    private BorderService borderService;

    @Override
    public Component getTitle(Player player) {
        return Component.text("Visual Border");
    }

    @Override
    public int getRows(Player player) {
        return 3;
    }

    @Override
    public Map<Integer, MenuItem> getButtons(Player player, MenuView view) {
        Map<Integer, MenuItem> buttons = new HashMap<>();

        boolean enabled = borderService.isWorldBorderEnabled();
        buttons.put(
                SLOT_TOGGLE,
                MenuItem.of(
                        ItemBuilder.of(enabled ? Material.LIME_DYE : Material.GRAY_DYE)
                                .name("<aqua>Visual Border")
                                .lore(
                                        " ",
                                        enabled ? "<yellow>» <green>Enabled" : "<green>  Enabled",
                                        enabled ? "<red>  Disabled" : "<yellow>» <red>Disabled",
                                        " ")
                                .build(),
                        (clickedPlayer, clickType) -> {
                            if (!clickedPlayer.hasPermission(Permission.HOST_PERMISSION)) return;
                            playClick(clickedPlayer);
                            borderService.setWorldBorderEnabled(!enabled);
                            open(clickedPlayer);
                        }));

        double damage = borderService.getWorldBorderDamage();
        buttons.put(
                SLOT_DAMAGE,
                MenuItem.of(
                        ItemBuilder.of(Material.IRON_SWORD)
                                .name("<red>Damage")
                                .lore(
                                        " ",
                                        "<gray>Current: <white>" + damage,
                                        " ",
                                        "<gray>Left-click to increase (+0.2).",
                                        "<gray>Right-click to decrease (-0.2).",
                                        " ")
                                .build(),
                        (clickedPlayer, clickType) -> {
                            if (!clickedPlayer.hasPermission(Permission.HOST_PERMISSION)) return;
                            playClick(clickedPlayer);
                            double delta = clickType.isRightClick() ? -0.2 : 0.2;
                            borderService.setWorldBorderDamage(damage + delta);
                            open(clickedPlayer);
                        }));

        double buffer = borderService.getWorldBorderDamageBuffer();
        buttons.put(
                SLOT_BUFFER,
                MenuItem.of(
                        ItemBuilder.of(Material.SHIELD)
                                .name("<yellow>Damage Buffer")
                                .lore(
                                        " ",
                                        "<gray>Current: <white>" + buffer + " blocks",
                                        " ",
                                        "<gray>Left-click to increase (+1.0).",
                                        "<gray>Right-click to decrease (-1.0).",
                                        " ")
                                .build(),
                        (clickedPlayer, clickType) -> {
                            if (!clickedPlayer.hasPermission(Permission.HOST_PERMISSION)) return;
                            playClick(clickedPlayer);
                            double delta = clickType.isRightClick() ? -1.0 : 1.0;
                            borderService.setWorldBorderDamageBuffer(buffer + delta);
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
