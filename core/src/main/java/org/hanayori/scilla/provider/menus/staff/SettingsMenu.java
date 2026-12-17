package org.hanayori.scilla.provider.menus.staff;

import io.papermc.paper.registry.data.dialog.input.DialogInput;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.hanayori.aster.component.Inject;
import org.hanayori.aster.dialog.DialogBuilder;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.aster.menu.MenuView;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.scenario.ScenarioService;
import org.hanayori.scilla.manager.PracticeService;
import org.hanayori.scilla.manager.WorldService;
import org.hanayori.scilla.manager.border.BorderService;
import org.hanayori.scilla.provider.dialogs.BorderDialog;
import org.hanayori.scilla.provider.menus.MenuItem;
import org.hanayori.scilla.provider.menus.ScillaMenu;
import org.hanayori.scilla.provider.menus.staff.configuration.ConfigMenu;
import org.hanayori.scilla.provider.menus.staff.configuration.SaveConfigsMenu;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.Permission;
import org.hanayori.aster.util.text.TextUtil;
import org.hanayori.scilla.utils.Utilities;

import java.util.HashMap;
import java.util.Map;

public class SettingsMenu extends ScillaMenu {

    private static final int SLOT_WHITELIST_ADD = 12;
    private static final int SLOT_WHITELIST_TOGGLE = 13;
    private static final int SLOT_WHITELIST_VIEW = 14;
    private static final int SLOT_PRACTICE = 20;
    private static final int SLOT_WORLD_EDITOR = 22;
    private static final int SLOT_SAVE_CONFIGS = 24;
    private static final int SLOT_CONFIG = 30;
    private static final int SLOT_BORDER_VISUAL = 31;
    private static final int SLOT_SCENARIOS = 32;

    @Inject
    private GameService gameService;

    @Inject
    private PracticeService practiceService;

    @Inject
    private WorldService worldService;

    @Inject
    private BorderService borderService;

    @Inject
    private ScenarioService scenarioService;

    @Override
    public Component getTitle(Player player) {
        return Component.text("Settings");
    }

    @Override
    public int getRows(Player player) {
        return 5;
    }

    @Override
    public Map<Integer, MenuItem> getButtons(Player player, MenuView view) {
        Map<Integer, MenuItem> buttons = new HashMap<>();

        buttons.put(SLOT_WHITELIST_ADD, buildWhitelistAddButton());
        buttons.put(SLOT_WHITELIST_TOGGLE, buildWhitelistToggleButton());
        buttons.put(SLOT_WHITELIST_VIEW, buildWhitelistedPlayerButton());
        buttons.put(SLOT_PRACTICE, buildPracticeButton());
        buttons.put(SLOT_WORLD_EDITOR, buildWorldEditorButton());
        buttons.put(SLOT_SAVE_CONFIGS, buildSaveConfigsButton());
        buttons.put(SLOT_CONFIG, buildConfigButton());
        buttons.put(SLOT_BORDER_VISUAL, buildBorderVisualButton());
        buttons.put(SLOT_SCENARIOS, buildScenariosButton());

        return buttons;
    }

    private MenuItem buildWhitelistAddButton() {
        return MenuItem.of(
                ItemBuilder.of(Material.WRITABLE_BOOK)
                        .name("<dark_green>Whitelist Add")
                        .lore(" ", "<gray>Click to add player to whitelist", " ")
                        .build(),
                (clickedPlayer, clickType) -> {
                    if (!clickedPlayer.hasPermission(Permission.HOST_PERMISSION)) return;
                    playClick(clickedPlayer);
                    clickedPlayer.closeInventory();
                    DialogBuilder.of("Whitelist Add")
                            .input(DialogInput.text("input", Component.text("Player Name"))
                                    .maxLength(16)
                                    .build())
                            .button("<green>Add", (p, response) -> handleWhitelistAdd(p, response.getText("input")))
                            .button("<red>Cancel")
                            .open(clickedPlayer);
                });
    }

    private void handleWhitelistAdd(Player player, String target) {
        if (!isValidName(target)) {
            player.sendRichMessage(Message.WHITELIST_NAME_NOT_VALID);
            return;
        }
        if (gameService.getRegistry().getWhitelistPlayers().contains(target)) {
            player.sendRichMessage(Message.WHITELIST_PLAYER_ALREADY_WHITELISTED.replace("<player>", target));
            return;
        }
        gameService.getRegistry().getWhitelistPlayers().add(target);
        player.sendRichMessage(Message.WHITELIST_ADD.replace("<player>", target));
    }

    private MenuItem buildWhitelistToggleButton() {
        return MenuItem.of(
                buildToggleItem(
                        Material.RAIL, "<gold>Whitelist", gameService.getRegistry().isWhitelist()),
                (clickedPlayer, clickType) -> {
                    if (!clickedPlayer.hasPermission(Permission.HOST_PERMISSION)) return;
                    playClick(clickedPlayer);
                    gameService
                            .getRegistry()
                            .setWhitelist(
                                    clickedPlayer, !gameService.getRegistry().isWhitelist());
                    open(clickedPlayer);
                });
    }

    private MenuItem buildWhitelistedPlayerButton() {
        return MenuItem.of(
                ItemBuilder.of(
                                Utilities.createSkull(
                                        "http://textures.minecraft.net/texture/92607d664798962e10e8d7942b35f07119f8b4b846bcd53deeba1e532747b46"))
                        .name("<light_purple>Whitelisted Players")
                        .lore(" ", "<gray>Click to show all Whitelisted Players", " ")
                        .build(),
                (clickedPlayer, clickType) -> {
                    if (!clickedPlayer.hasPermission(Permission.HOST_PERMISSION)) return;
                    playClick(clickedPlayer);
                    new WhitelistMenu().open(clickedPlayer);
                });
    }

    private MenuItem buildPracticeButton() {
        return MenuItem.of(
                buildToggleItem(Material.DIAMOND_SWORD, "<aqua>Practice Arena", practiceService.isOpened()),
                (clickedPlayer, clickType) -> {
                    if (!clickedPlayer.hasPermission(Permission.HOST_PERMISSION)) return;
                    playClick(clickedPlayer);
                    practiceService.setOpened(!practiceService.isOpened(), clickedPlayer);
                    open(clickedPlayer);
                });
    }

    private MenuItem buildWorldEditorButton() {
        return MenuItem.of(
                ItemBuilder.of(Material.GRASS_BLOCK)
                        .name("<green>World Editor")
                        .lore(" ", "<gray>Click to open World Editor", "<gray>menu.", " ")
                        .build(),
                (clickedPlayer, clickType) -> {
                    if (!clickedPlayer.hasPermission(Permission.HOST_PERMISSION)) return;
                    playClick(clickedPlayer);
                    new WorldEditorMenu().open(clickedPlayer);
                });
    }

    private MenuItem buildSaveConfigsButton() {
        return MenuItem.of(
                ItemBuilder.of(Material.ANVIL)
                        .name("<gold>Save Configurations")
                        .lore(" ", "<gray>Click to save or load", "<gray>config and scenario.", " ")
                        .build(),
                (clickedPlayer, clickType) -> {
                    if (!clickedPlayer.hasPermission(Permission.HOST_PERMISSION)) return;
                    playClick(clickedPlayer);
                    new SaveConfigsMenu().open(clickedPlayer);
                });
    }

    private MenuItem buildConfigButton() {
        return MenuItem.of(
                ItemBuilder.of(Material.BOOK)
                        .name("<gold>Configuration")
                        .lore(" ", "<gray>Click to open uhc game", "<gray>configuration menu.", " ")
                        .build(),
                (clickedPlayer, clickType) -> {
                    if (!clickedPlayer.hasPermission(Permission.HOST_PERMISSION)) return;
                    playClick(clickedPlayer);
                    new ConfigMenu(gameService.getGame().getSetting()).open(clickedPlayer);
                });
    }

    private MenuItem buildBorderVisualButton() {
        return MenuItem.of(
                ItemBuilder.of(Material.RED_STAINED_GLASS)
                        .name("<red>Border Visual")
                        .lore(" ", "<gray>Click to configure Glass,", "<gray>Bedrock, and Visual Borders.", " ")
                        .build(),
                (clickedPlayer, clickType) -> {
                    if (!clickedPlayer.hasPermission(Permission.HOST_PERMISSION)) return;
                    playClick(clickedPlayer);
                    clickedPlayer.closeInventory();
                    BorderDialog.open(clickedPlayer, borderService, p -> new SettingsMenu().open(p));
                });
    }

    private MenuItem buildScenariosButton() {
        return MenuItem.of(
                ItemBuilder.of(Material.PAPER)
                        .name("<dark_green>Scenarios")
                        .lore(" ", "<gray>Click to open toggleable", "<gray>scenarios menu", " ")
                        .build(),
                (clickedPlayer, clickType) -> {
                    if (!clickedPlayer.hasPermission(Permission.HOST_PERMISSION)) return;
                    playClick(clickedPlayer);
                    new ScenariosAdminMenu().open(clickedPlayer);
                });
    }

    private ItemStack buildToggleItem(Material material, String name, boolean enabled) {
        return ItemBuilder.of(material)
                .name(name)
                .lore(
                        " ",
                        "<gray>Click to toggle "
                                + PlainTextComponentSerializer.plainText().serialize(TextUtil.colorize(name)),
                        " ",
                        enabled ? "<yellow>» <green>Enabled" : "<green>  Enabled",
                        enabled ? "<red>  Disabled" : "<yellow>» <red>Disabled",
                        " ")
                .build();
    }

    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    private boolean isValidName(String name) {
        return name != null && name.matches("^\\w{3,16}$");
    }
}
