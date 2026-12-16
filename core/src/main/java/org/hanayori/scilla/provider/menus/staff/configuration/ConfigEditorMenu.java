package org.hanayori.scilla.provider.menus.staff.configuration;

import lombok.RequiredArgsConstructor;
import io.papermc.paper.registry.data.dialog.input.DialogInput;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.hanayori.aster.component.Inject;
import org.hanayori.aster.dialog.DialogBuilder;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.aster.menu.MenuView;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.game.GameSetting;
import org.hanayori.scilla.config.impl.UHCConfig;
import org.hanayori.scilla.provider.menus.MenuItem;
import org.hanayori.scilla.provider.menus.ScillaMenu;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.Permission;

import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
public class ConfigEditorMenu extends ScillaMenu {

    private static final int SLOT_RENAME = 10;
    private static final int SLOT_DEFAULT = 13;
    private static final int SLOT_DELETE = 16;

    @Inject
    private GameService gameService;

    @Inject
    private UHCConfig uhcConfig;

    private final GameSetting setting;

    @Override
    public Component getTitle(Player player) {
        return Component.text("Config Editor");
    }

    @Override
    public int getRows(Player player) {
        return 3;
    }

    @Override
    public Map<Integer, MenuItem> getButtons(Player player, MenuView view) {
        Map<Integer, MenuItem> buttons = new HashMap<>();

        buttons.put(SLOT_RENAME, buildRenameButton());
        buttons.put(SLOT_DEFAULT, buildDefaultButton());
        buttons.put(SLOT_DELETE, buildDeleteButton());

        return buttons;
    }

    private MenuItem buildRenameButton() {
        return MenuItem.of(
                ItemBuilder.of(Material.NAME_TAG)
                        .name("<gold>Rename")
                        .lore(" ", "<gray>Click to rename this config.", " ")
                        .build(),
                (player, clickType) -> {
                    if (!player.hasPermission(Permission.HOST_PERMISSION)) return;
                    playClick(player);
                    player.closeInventory();
                    String initialName = setting.getConfigName() != null ? setting.getConfigName() : "";
                    DialogBuilder.of("Rename Config")
                            .input(DialogInput.text("input", Component.text("Config Name"))
                                    .initial(initialName)
                                    .build())
                            .button("<green>Rename", (p, response) -> handleRename(p, response.getText("input")))
                            .button("<red>Cancel")
                            .open(player);
                });
    }

    private void handleRename(Player player, String name) {
        if (name == null || name.isEmpty()) return;

        setting.setConfigName(name);

        uhcConfig.getGameConfig().get(setting.getConfigId()).setName(name);
        uhcConfig.save();

        player.sendRichMessage(Message.CONFIG_EDIT_NAME.replace("<name>", name));
    }

    private MenuItem buildDefaultButton() {
        return MenuItem.of(
                ItemBuilder.of(Material.LEVER)
                        .name("<light_purple>Default")
                        .lore(
                                " ",
                                "<gray>If enabled this config will be",
                                "<gray>use as default config.",
                                " ",
                                "<white>Currently<gray>: " + (setting.isDef() ? "<green>Enabled" : "<red>Disabled"),
                                " ")
                        .build(),
                (player, clickType) -> {
                    if (!player.hasPermission(Permission.HOST_PERMISSION)) return;
                    if (setting.isDef()) {
                        player.sendRichMessage(
                                "<red>You have to set other configuration to the default config, and this will no longer be the default config.");
                        return;
                    }

                    for (GameSetting allConfig : gameService.getGameSettingMap().values()) {
                        if (allConfig.isDef()) {
                            allConfig.setDef(false);
                            gameService.saveGame(allConfig);
                        }
                    }

                    setting.setDef(true);
                    gameService.saveGame(setting);

                    playClick(player);
                    open(player);
                });
    }

    private MenuItem buildDeleteButton() {
        return MenuItem.of(
                ItemBuilder.of(Material.REDSTONE)
                        .name("<red>Delete Config")
                        .lore(" ", "<gray>Shift-Click to delete this config.", " ")
                        .build(),
                (player, clickType) -> {
                    if (!player.hasPermission(Permission.HOST_PERMISSION) || !clickType.isShiftClick()) return;
                    if (gameService.getGameSettingMap().remove(setting.getConfigId()) != null) {
                        uhcConfig.getGameConfig().remove(setting.getConfigId());
                        playClick(player);
                        player.closeInventory();
                    }
                });
    }
}
