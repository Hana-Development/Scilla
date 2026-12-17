package org.hanayori.scilla.provider.dialogs;

import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.dialog.DialogResponseView;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.input.DialogInput;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import lombok.experimental.UtilityClass;
import net.kyori.adventure.text.event.ClickCallback;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.hanayori.aster.util.text.TextUtil;
import org.hanayori.scilla.manager.border.BorderService;
import org.hanayori.scilla.utils.Permission;
import org.hanayori.scilla.utils.Utilities;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

@UtilityClass
public class BorderDialog {

    private final ClickCallback.Options SINGLE_USE = ClickCallback.Options.builder()
            .uses(1)
            .lifetime(Duration.ofMinutes(5))
            .build();

    private final int MAX_WALL_HEIGHT = 20;
    private final float DEFAULT_MAX_DAMAGE = 10f;
    private final float DEFAULT_MAX_BUFFER = 20f;

    public void open(
            @NotNull Player player,
            @NotNull BorderService borderService,
            @NotNull Consumer<Player> onBack) {
        Material glassBlock = borderService.getVisualBorderBlock();
        boolean hasGlassBlock = glassBlock != null && glassBlock != Material.AIR;
        Material glassIcon = hasGlassBlock ? glassBlock : Material.RED_STAINED_GLASS;
        String glassBlockName = hasGlassBlock ? Utilities.getFormattedName(glassBlock.name()) : "None";
        Material bedrockBlock = borderService.getBorderBlock() != null ? borderService.getBorderBlock() : Material.BEDROCK;

        List<ActionButton> actions = List.of(
                button(
                        "<white>" + BlockPickerDialog.spriteTag(glassIcon) + " <red>Glass Border",
                        "<gray>Status: " + statusText(borderService.isGlassBorderEnabled())
                                + "\n<gray>Block: <white>" + glassBlockName
                                + "\n\n<gray>Click to configure Glass Border.",
                        130,
                        (p, response) -> openGlassBorder(p, borderService, onBack)),
                button(
                        "<white>" + BlockPickerDialog.spriteTag(bedrockBlock) + " <dark_gray>Bedrock Border",
                        "<gray>Status: " + statusText(borderService.isBedrockBorderEnabled())
                                + "\n<gray>Block: <white>" + Utilities.getFormattedName(bedrockBlock.name())
                                + "\n<gray>Height: <white>" + borderService.getBorderHeight()
                                + "\n\n<gray>Click to configure Bedrock Border.",
                        130,
                        (p, response) -> openBedrockBorder(p, borderService, onBack)),
                button(
                        "<white>" + BlockPickerDialog.spriteTag(Material.BEACON) + " <aqua>Visual Border",
                        "<gray>Status: " + statusText(borderService.isWorldBorderEnabled())
                                + "\n<gray>Damage: <white>" + borderService.getWorldBorderDamage()
                                + "\n<gray>Damage Buffer: <white>" + borderService.getWorldBorderDamageBuffer()
                                + "\n\n<gray>Click to configure Visual Border.",
                        130,
                        (p, response) -> openVisualBorder(p, borderService, onBack)));

        DialogBase base = DialogBase.builder(TextUtil.colorize("Border Visual"))
                .canCloseWithEscape(true)
                .afterAction(DialogBase.DialogAfterAction.CLOSE)
                .body(List.of(DialogBody.plainMessage(
                        TextUtil.colorize("<gray>Configure Glass, Bedrock, and Visual Borders."))))
                .build();

        DialogType type = DialogType.multiAction(actions)
                .columns(3)
                .exitAction(backButton(onBack))
                .build();

        player.showDialog(Dialog.create(factory -> factory.empty().base(base).type(type)));
    }

    public void openGlassBorder(
            @NotNull Player player,
            @NotNull BorderService borderService,
            @NotNull Consumer<Player> onBack) {
        Material currentBlock = borderService.getVisualBorderBlock();
        String currentBlockDisplay = currentBlock != null && currentBlock != Material.AIR
                ? BlockPickerDialog.formatBlockLabel(currentBlock, false)
                : "<red>None";

        DialogBase base = DialogBase.builder(TextUtil.colorize("Glass Border"))
                .canCloseWithEscape(true)
                .afterAction(DialogBase.DialogAfterAction.CLOSE)
                .body(List.of(DialogBody.plainMessage(TextUtil.colorize(
                        "<gray>Current Block: " + currentBlockDisplay))))
                .inputs(List.of(DialogInput.bool("enabled", TextUtil.colorize("<red>Glass Border"))
                        .initial(borderService.isGlassBorderEnabled())
                        .build()))
                .build();

        List<ActionButton> actions = List.of(
                button(
                        "<yellow>Block Type",
                        "<gray>Click to choose glass block.",
                        150,
                        (p, response) -> {
                            if (!p.hasPermission(Permission.HOST_PERMISSION)) return;
                            applyGlassInputs(borderService, response);
                            BlockPickerDialog.openGlassBlocks(
                                    p,
                                    "Glass Border Block",
                                    borderService.getVisualBorderBlock(),
                                    (pickerPlayer, selected) -> {
                                        if (!pickerPlayer.hasPermission(Permission.HOST_PERMISSION)) return;
                                        borderService.setVisualBorderBlock(selected);
                                        openGlassBorder(pickerPlayer, borderService, onBack);
                                    },
                                    pickerPlayer -> openGlassBorder(pickerPlayer, borderService, onBack));
                        }),
                button(
                        "<green>Save",
                        "<gray>Save Glass Border settings.",
                        150,
                        (p, response) -> {
                            if (!p.hasPermission(Permission.HOST_PERMISSION)) return;
                            applyGlassInputs(borderService, response);
                            open(p, borderService, onBack);
                        }));

        DialogType type = DialogType.multiAction(actions)
                .columns(2)
                .exitAction(backButton(p -> open(p, borderService, onBack)))
                .build();

        player.showDialog(Dialog.create(factory -> factory.empty().base(base).type(type)));
    }

    public void openBedrockBorder(
            @NotNull Player player,
            @NotNull BorderService borderService,
            @NotNull Consumer<Player> onBack) {
        Material currentBlock = borderService.getBorderBlock() != null ? borderService.getBorderBlock() : Material.BEDROCK;
        int currentHeight = Math.clamp(borderService.getBorderHeight(), 1, MAX_WALL_HEIGHT);

        DialogBase base = DialogBase.builder(TextUtil.colorize("Bedrock Border"))
                .canCloseWithEscape(true)
                .afterAction(DialogBase.DialogAfterAction.CLOSE)
                .body(List.of(DialogBody.plainMessage(TextUtil.colorize(
                        "<gray>Current Block: " + BlockPickerDialog.formatBlockLabel(currentBlock, false)))))
                .inputs(List.of(
                        DialogInput.bool("enabled", TextUtil.colorize("<dark_gray>Bedrock Border"))
                                .initial(borderService.isBedrockBorderEnabled())
                                .build(),
                        DialogInput.numberRange("height", TextUtil.colorize("<yellow>Wall Height"), 1, MAX_WALL_HEIGHT)
                                .initial((float) currentHeight)
                                .step(1f)
                                .build()))
                .build();

        List<ActionButton> actions = List.of(
                button(
                        "<yellow>Block Type",
                        "<gray>Click to choose block type.",
                        150,
                        (p, response) -> {
                            if (!p.hasPermission(Permission.HOST_PERMISSION)) return;
                            applyBedrockInputs(borderService, response);
                            BlockPickerDialog.openFullBlocks(
                                    p,
                                    "Bedrock Border Block",
                                    currentBlock,
                                    (pickerPlayer, selected) -> {
                                        if (!pickerPlayer.hasPermission(Permission.HOST_PERMISSION)) return;
                                        borderService.setBorderBlock(selected);
                                        openBedrockBorder(pickerPlayer, borderService, onBack);
                                    },
                                    pickerPlayer -> openBedrockBorder(pickerPlayer, borderService, onBack));
                        }),
                button(
                        "<green>Save",
                        "<gray>Save Bedrock Border settings.",
                        150,
                        (p, response) -> {
                            if (!p.hasPermission(Permission.HOST_PERMISSION)) return;
                            applyBedrockInputs(borderService, response);
                            open(p, borderService, onBack);
                        }));

        DialogType type = DialogType.multiAction(actions)
                .columns(2)
                .exitAction(backButton(p -> open(p, borderService, onBack)))
                .build();

        player.showDialog(Dialog.create(factory -> factory.empty().base(base).type(type)));
    }

    public void openVisualBorder(
            @NotNull Player player,
            @NotNull BorderService borderService,
            @NotNull Consumer<Player> onBack) {
        float damage = (float) Math.max(0.0, borderService.getWorldBorderDamage());
        float buffer = (float) Math.max(0.0, borderService.getWorldBorderDamageBuffer());
        float maxDamage = Math.max(DEFAULT_MAX_DAMAGE, (float) Math.ceil(damage));
        float maxBuffer = Math.max(DEFAULT_MAX_BUFFER, (float) Math.ceil(buffer));

        DialogBase base = DialogBase.builder(TextUtil.colorize("Visual Border"))
                .canCloseWithEscape(true)
                .afterAction(DialogBase.DialogAfterAction.CLOSE)
                .inputs(List.of(
                        DialogInput.bool("enabled", TextUtil.colorize("<aqua>Visual Border"))
                                .initial(borderService.isWorldBorderEnabled())
                                .build(),
                        DialogInput.numberRange("damage", TextUtil.colorize("<red>Damage"), 0f, maxDamage)
                                .initial(damage)
                                .step(0.2f)
                                .build(),
                        DialogInput.numberRange("buffer", TextUtil.colorize("<yellow>Damage Buffer (blocks)"), 0f, maxBuffer)
                                .initial(buffer)
                                .step(1f)
                                .build()))
                .build();

        ActionButton saveButton = button(
                "<green>Save",
                "<gray>Save Visual Border settings.",
                150,
                (p, response) -> {
                    if (!p.hasPermission(Permission.HOST_PERMISSION)) return;
                    applyVisualInputs(borderService, response);
                    open(p, borderService, onBack);
                });

        DialogType type = DialogType.confirmation(saveButton, backButton(p -> open(p, borderService, onBack)));
        player.showDialog(Dialog.create(factory -> factory.empty().base(base).type(type)));
    }

    private void applyGlassInputs(BorderService borderService, DialogResponseView response) {
        Boolean enabled = response.getBoolean("enabled");
        if (enabled != null) {
            if (enabled
                    && (borderService.getVisualBorderBlock() == null
                            || borderService.getVisualBorderBlock() == Material.AIR)) {
                borderService.setVisualBorderBlock(Material.RED_STAINED_GLASS);
            }
            borderService.setGlassBorderEnabled(enabled);
        }
    }

    private void applyBedrockInputs(BorderService borderService, DialogResponseView response) {
        Boolean enabled = response.getBoolean("enabled");
        if (enabled != null) {
            borderService.setBedrockBorderEnabled(enabled);
        }
        Float height = response.getFloat("height");
        if (height != null) {
            borderService.setBorderHeight(Math.clamp(Math.round(height), 1, MAX_WALL_HEIGHT));
        }
    }

    private void applyVisualInputs(BorderService borderService, DialogResponseView response) {
        Boolean enabled = response.getBoolean("enabled");
        if (enabled != null) {
            borderService.setWorldBorderEnabled(enabled);
        }
        Float damage = response.getFloat("damage");
        if (damage != null) {
            borderService.setWorldBorderDamage(damage);
        }
        Float buffer = response.getFloat("buffer");
        if (buffer != null) {
            borderService.setWorldBorderDamageBuffer(buffer);
        }
    }

    private ActionButton button(
            String label, String tooltip, int width, BiConsumer<Player, DialogResponseView> onClick) {
        return ActionButton.builder(TextUtil.colorize(label))
                .tooltip(TextUtil.colorize(tooltip))
                .width(width)
                .action(DialogAction.customClick(
                        (response, audience) -> {
                            if (audience instanceof Player p) {
                                onClick.accept(p, response);
                            }
                        },
                        SINGLE_USE))
                .build();
    }

    private ActionButton backButton(Consumer<Player> onBack) {
        return ActionButton.builder(TextUtil.colorize("<red>Back"))
                .width(150)
                .action(DialogAction.customClick(
                        (response, audience) -> {
                            if (audience instanceof Player p) {
                                onBack.accept(p);
                            }
                        },
                        SINGLE_USE))
                .build();
    }

    private String statusText(boolean enabled) {
        return enabled ? "<green>Enabled" : "<red>Disabled";
    }
}
