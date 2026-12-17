package org.hanayori.scilla.provider.menus.staff.configuration;

import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.hanayori.aster.component.Inject;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.aster.menu.MenuView;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.game.GameState;
import org.hanayori.scilla.game.GameSetting;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.scenario.ScenarioService;
import org.hanayori.scilla.provider.menus.MenuItem;
import org.hanayori.scilla.provider.menus.ScillaPaginatedMenu;
import org.hanayori.scilla.utils.Permission;
import org.hanayori.scilla.utils.PlayerUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public class SaveConfigsMenu extends ScillaPaginatedMenu {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private static final int SLOT_CREATE = 22;

    @Inject
    private GameService gameService;

    @Inject
    private ScenarioService scenarioService;

    @Override
    public Component getTitle(Player player) {
        return Component.text("Saved Configurations");
    }

    @Override
    public int getRows(Player player) {
        return 3;
    }

    @Override
    public List<MenuItem> getButtons(Player player, MenuView view) {
        return gameService.getGameSettingMap().values().stream()
                .map(this::buildConfigButton)
                .collect(Collectors.toList());
    }

    private MenuItem buildConfigButton(GameSetting setting) {
        return MenuItem.of(
                ItemBuilder.of(Material.PAPER)
                        .name(setting.getConfigName())
                        .lore(getLore(setting))
                        .build(),
                (player, clickType) -> {
                    if (!player.hasPermission(Permission.HOST_PERMISSION)) return;
                    if (clickType.isLeftClick()) {
                        if (gameService.getRegistry().getState() == GameState.SCATTERING) {
                            player.sendRichMessage(
                                    "<red>You cannot load a config while players are being scattered.");
                            return;
                        }
                        gameService.loadGame(setting.getConfigId());
                        player.sendRichMessage(
                                "<#607B89>You've loaded game <#74D2ED>" + setting.getConfigName() + "<#607B89>.");
                        player.closeInventory();
                    } else if (clickType.isRightClick()) {
                        new ConfigEditorMenu(setting).open(player);
                    }
                });
    }

    @Override
    public Map<Integer, MenuItem> getBorderButtons(Player player, MenuView view) {
        return Map.of(
                SLOT_CREATE,
                MenuItem.of(
                        ItemBuilder.of(Material.EMERALD_BLOCK)
                                .name("<green>Create New Config")
                                .lore("<gray>Click to save current config", "<gray>as new config.")
                                .build(),
                        (clickedPlayer, clickType) -> {
                            if (!player.hasPermission(Permission.HOST_PERMISSION)) return;
                            createNewConfig(clickedPlayer);
                        }));
    }

    private void createNewConfig(Player player) {
        String formatDateTime = getCurrentFormattedDate();
        List<String> scenarios = scenarioService.getEnabledScenarios().stream()
                .map(Scenario::getName)
                .toList();

        GameSetting original = gameService.getGame().getSetting();
        GameSetting newSetting = new GameSetting(original);

        newSetting.setConfigId(UUID.randomUUID());
        newSetting.setDef(false);
        newSetting.setSavedBy(player.getName());
        newSetting.setSavedDate(formatDateTime);
        newSetting.setEnabledScenarios(scenarios);
        newSetting.setConfigName("Config-" + System.currentTimeMillis());

        gameService.getGameSettingMap().put(newSetting.getConfigId(), newSetting);
        gameService.saveGame(newSetting);

        PlayerUtils.playSound(player, Sound.ENTITY_EXPERIENCE_ORB_PICKUP);
        player.sendRichMessage("<green>Created new config!");
        player.closeInventory();
    }

    private String getCurrentFormattedDate() {
        LocalDateTime now = LocalDateTime.now(gameService.getRegistry().getZoneId());
        return now.format(DATE_FORMATTER);
    }

    private List<String> getLore(GameSetting setting) {
        List<String> lore = new ArrayList<>();
        lore.add(" ");
        lore.add("<white>Config Id<gray>: <#74D2ED>" + setting.getConfigId());
        lore.add("<white>Default<gray>: <#74D2ED>" + setting.isDef());
        lore.add(" ");
        lore.add("<white>Team Size<gray>: <#74D2ED>" + setting.getTeamSize());
        lore.add("<white>Scenarios<gray>:");

        if (setting.getEnabledScenarios().isEmpty()) {
            lore.add("  <gray>- <red>None");
        } else {
            setting.getEnabledScenarios().forEach(s -> lore.add("  <gray>- <#74D2ED>" + s));
        }

        lore.add(" ");
        lore.add("<white>Saved By<gray>: <#74D2ED>" + setting.getSavedBy());
        lore.add("<white>Saved Date<gray>: <#74D2ED>" + setting.getSavedDate());
        lore.add(" ");
        lore.add("<gray>Left-click to use this game config.");
        lore.add("<gray>Right-click to open editor menu.");
        lore.add(" ");
        return lore;
    }
}
