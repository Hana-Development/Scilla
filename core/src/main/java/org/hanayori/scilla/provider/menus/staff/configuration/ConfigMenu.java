package org.hanayori.scilla.provider.menus.staff.configuration;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import io.papermc.paper.registry.data.dialog.input.DialogInput;
import io.papermc.paper.registry.data.dialog.input.SingleOptionDialogInput;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.hanayori.aster.component.Inject;
import org.hanayori.aster.dialog.DialogBuilder;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.aster.menu.MenuView;
import org.hanayori.scilla.game.ConfigType;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.game.GameSetting;
import org.hanayori.scilla.game.GameState;
import org.hanayori.scilla.manager.border.BorderService;
import org.hanayori.scilla.provider.menus.MenuItem;
import org.hanayori.scilla.provider.menus.ScillaPaginatedMenu;
import org.hanayori.scilla.provider.menus.user.ScenariosMenu;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.Permission;
import org.hanayori.scilla.utils.UHCUtils;
import org.hanayori.scilla.utils.Utilities;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

@RequiredArgsConstructor
public class ConfigMenu extends ScillaPaginatedMenu {

    private static final String VALUE_SEPARATOR = "<gray>: <white>";
    private static final int SLOT_HOST = 4;
    private static final int SLOT_SCENARIOS = 40;

    @Inject
    private GameService gameService;

    @Inject
    private BorderService borderService;

    private final GameSetting setting;

    @Override
    public Component getTitle(Player player) {
        return Component.text("Configuration");
    }

    @Override
    public int getRows(Player player) {
        return 5;
    }

    @Override
    public List<MenuItem> getButtons(Player player, MenuView view) {
        List<MenuItem> buttons = new ArrayList<>();

        for (ConfigType configType : ConfigType.values()) {
            if (configType.getMaterial() == Material.POTION) continue;
            switch (configType) {
                case GAME_TYPE -> buttons.add(buildTeamSizeButton());
                case BORDER_SIZE -> buttons.add(buildBorderButton());
                default -> buttons.add(buildConfigButton(configType, configType.get(setting)));
            }
        }

        for (PotionConfig potion : PotionConfig.values()) {
            boolean current = potion.getCurrent(setting);
            buttons.add(MenuItem.of(buildPotionConfigItem(potion, current), (clickedPlayer, clickType) -> {
                if (!player.hasPermission(Permission.HOST_PERMISSION)) return;
                setting.setConfig(potion.getConfigType(), !potion.getCurrent(setting), player);
                playClick(clickedPlayer);
                open(player);
            }));
        }

        return buttons;
    }

    @Override
    public Map<Integer, MenuItem> getBorderButtons(Player player, MenuView view) {
        return Map.of(
                SLOT_HOST,
                MenuItem.of(ItemBuilder.of(
                                Utilities.createSkull(
                                        "http://textures.minecraft.net/texture/5a559548dacceefb14ee938de2cd76a3d0c23ce053041bf48780088dda6d4c18"))
                        .name(
                                gameService.getRegistry().getHost() == null
                                        ? "<yellow>Host <red>TBD"
                                        : "<yellow>Host <white>"
                                                + gameService
                                                        .getRegistry()
                                                        .getHost()
                                                        .getName())
                        .lore(new ArrayList<>())
                        .build()),
                SLOT_SCENARIOS,
                MenuItem.of(
                        ItemBuilder.of(Material.BOOK)
                                .name("<dark_green>Scenarios")
                                .build(),
                        (clickedPlayer, clickType) -> {
                            new ScenariosMenu().open(clickedPlayer);
                            playClick(clickedPlayer);
                        }));
    }

    private MenuItem buildTeamSizeButton() {
        ConfigType configType = ConfigType.GAME_TYPE;
        return MenuItem.of(
                ItemBuilder.of(configType.getMaterial())
                        .name("<#74D2ED>Team Size" + VALUE_SEPARATOR + UHCUtils.getGameType())
                        .build(),
                (player, clickType) -> {
                    if (!player.hasPermission(Permission.HOST_PERMISSION)) return;
                    if (gameService.getRegistry().getState() != GameState.LOBBY) {
                        player.sendRichMessage(Message.WRONG_STATE);
                        return;
                    }

                    playClick(player);
                    openConfigChangeDialog(player, configType, setting.getTeamSize());
                });
    }

    private MenuItem buildBorderButton() {
        return MenuItem.of(
                ItemBuilder.of(Material.BEDROCK)
                        .name("<#74D2ED>Border Size" + VALUE_SEPARATOR + setting.getBorderSize())
                        .build(),
                (player, clickType) -> {
                    if (!player.hasPermission(Permission.HOST_PERMISSION)) return;
                    playClick(player);
                    openBorderSizeDialog(player);
                });
    }

    private void openBorderSizeDialog(Player player) {
        int currentSize = setting.getBorderSize();
        List<SingleOptionDialogInput.OptionEntry> options = new ArrayList<>();
        for (int size : borderService.getAllowedBorderSizes()) {
            options.add(SingleOptionDialogInput.OptionEntry.create(
                    String.valueOf(size), Component.text(size + "x" + size), size == currentSize));
        }

        player.closeInventory();
        DialogBuilder.of("Border Size")
                .input(DialogInput.singleOption("input", Component.text("Border Size"), options)
                        .build())
                .button("<green>Confirm & Save", (p, response) -> {
                    String selected = response.getText("input");
                    if (selected != null) {
                        int size = Integer.parseInt(selected);
                        if (size != currentSize) {
                            setting.setConfig(ConfigType.BORDER_SIZE, size, p);
                        }
                    }
                    open(p);
                })
                .button("<red>Cancel", p -> open(p))
                .open(player);
    }

    private MenuItem buildConfigButton(ConfigType configType, Object value) {
        return MenuItem.of(
                ItemBuilder.of(configType.getMaterial())
                        .name("<#74D2ED>" + Utilities.getFormattedName(configType.name()) + VALUE_SEPARATOR + value)
                        .build(),
                (player, clickType) -> {
                    if (!player.hasPermission(Permission.HOST_PERMISSION)) return;
                    if (gameService.getRegistry().getState() != GameState.LOBBY) {
                        player.sendRichMessage(Message.WRONG_STATE);
                        return;
                    }

                    if (configType.getExpectedType() == Integer.class) {
                        playClick(player);
                        openConfigChangeDialog(player, configType, (int) value);
                    } else {
                        setting.setConfig(configType, !(boolean) value, player);
                        playClick(player);
                        open(player);
                    }
                });
    }

    private void openConfigChangeDialog(Player player, ConfigType configType, int currentAmount) {
        String configName = Utilities.getFormattedName(configType.name());
        int max = Math.max(getMaxValue(configType), currentAmount);
        float initial = Math.clamp(currentAmount, 1, max);
        player.closeInventory();
        DialogBuilder.of("Edit " + configName)
                .input(DialogInput.numberRange("input", Component.text(configName), 1, max)
                        .initial(initial)
                        .step(1f)
                        .build())
                .button("<green>Confirm & Save", (p, response) -> {
                    Float value = response.getFloat("input");
                    if (value != null) {
                        setting.setConfig(configType, Math.round(value), p);
                    }
                    open(p);
                })
                .button("<red>Cancel", p -> open(p))
                .open(player);
    }

    private int getMaxValue(ConfigType configType) {
        return switch (configType) {
            case GAME_TYPE -> 20;
            case FINAL_HEAL, GRACE_PERIOD -> 60;
            case APPLE_RATE -> 100;
            default -> 120;
        };
    }

    private ItemStack buildPotionConfigItem(PotionConfig potion, boolean config) {
        return ItemBuilder.potion()
                .name("<#74D2ED>" + potion.getName() + VALUE_SEPARATOR + config)
                .addEffect(new PotionEffect(potion.getPotion(), 20 * 30, 1))
                .build();
    }

    @RequiredArgsConstructor
    private enum PotionConfig {
        SPEED_1(PotionEffectType.SPEED, "Speed 1", ConfigType.SPEED_1, GameSetting::isSpeed1),
        SPEED_2(PotionEffectType.SPEED, "Speed 2", ConfigType.SPEED_2, GameSetting::isSpeed2),
        STRENGTH_1(PotionEffectType.STRENGTH, "Strength 1", ConfigType.STRENGTH_1, GameSetting::isStrength1),
        STRENGTH_2(PotionEffectType.STRENGTH, "Strength 2", ConfigType.STRENGTH_2, GameSetting::isStrength2),
        POISON(PotionEffectType.POISON, "Poison", ConfigType.POISON, GameSetting::isPoison),
        INVISIBLE(PotionEffectType.INVISIBILITY, "Invisible", ConfigType.INVISIBLE, GameSetting::isInvisible);

        @Getter
        private final PotionEffectType potion;

        @Getter
        private final String name;

        @Getter
        private final ConfigType configType;

        private final Function<GameSetting, Boolean> valueExtractor;

        public boolean getCurrent(GameSetting setting) {
            return valueExtractor.apply(setting);
        }
    }
}
