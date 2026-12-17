package org.hanayori.scilla.provider.dialogs;

import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.input.DialogInput;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import lombok.experimental.UtilityClass;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickCallback;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.hanayori.aster.util.text.TextUtil;
import org.hanayori.scilla.utils.Utilities;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

@UtilityClass
public class BlockPickerDialog {

    private final ClickCallback.Options SINGLE_USE = ClickCallback.Options.builder()
            .uses(1)
            .lifetime(Duration.ofMinutes(5))
            .build();
    private final String SEARCH_KEY = "search";
    private final int COLUMNS = 3;
    private final int BUTTON_WIDTH = 120;
    private final Set<Material> INTERACTABLE_FULL_BLOCKS = Set.of(
            Material.BARREL,
            Material.BEE_NEST,
            Material.BEEHIVE,
            Material.BLAST_FURNACE,
            Material.CARTOGRAPHY_TABLE,
            Material.CHAIN_COMMAND_BLOCK,
            Material.CHISELED_BOOKSHELF,
            Material.COMMAND_BLOCK,
            Material.CRAFTER,
            Material.CRAFTING_TABLE,
            Material.DEEPSLATE_REDSTONE_ORE,
            Material.DISPENSER,
            Material.DROPPER,
            Material.FURNACE,
            Material.JIGSAW,
            Material.JUKEBOX,
            Material.LOOM,
            Material.NOTE_BLOCK,
            Material.REDSTONE_ORE,
            Material.REPEATING_COMMAND_BLOCK,
            Material.RESPAWN_ANCHOR,
            Material.SMITHING_TABLE,
            Material.SMOKER,
            Material.STRUCTURE_BLOCK,
            Material.TEST_BLOCK,
            Material.TEST_INSTANCE_BLOCK);

    private final Map<String, String> SPRITE_TAGS = loadSpriteTags();

    private volatile List<Material> cachedFullBlocks;
    private volatile List<Material> cachedGlassBlocks;

    public void openFullBlocks(
            @NotNull Player player,
            @NotNull String title,
            @Nullable Material current,
            @NotNull BiConsumer<Player, Material> onSelect,
            @NotNull Consumer<Player> onBack) {
        open(player, title, getFullBlocks(), current, "", onSelect, onBack);
    }

    public void openGlassBlocks(
            @NotNull Player player,
            @NotNull String title,
            @Nullable Material current,
            @NotNull BiConsumer<Player, Material> onSelect,
            @NotNull Consumer<Player> onBack) {
        open(player, title, getGlassBlocks(), current, "", onSelect, onBack);
    }

    private void open(
            @NotNull Player player,
            @NotNull String title,
            @NotNull List<Material> materials,
            @Nullable Material current,
            @NotNull String query,
            @NotNull BiConsumer<Player, Material> onSelect,
            @NotNull Consumer<Player> onBack) {
        String trimmedQuery = query.trim();
        List<Material> filtered = filterMaterials(materials, trimmedQuery);

        String currentName = current != null && current != Material.AIR
                ? Utilities.getFormattedName(current.name())
                : "None";
        String statusLine;
        if (filtered.isEmpty()) {
            String safeQuery = MiniMessage.miniMessage().escapeTags(trimmedQuery);
            statusLine = "<red>No blocks found matching <white>\"" + safeQuery + "\"<red>.";
        } else if (trimmedQuery.isEmpty()) {
            statusLine = "<gray>Current: <white>" + currentName + " <dark_gray>| <gray>Blocks: <white>" + filtered.size();
        } else {
            statusLine = "<gray>Current: <white>" + currentName + " <dark_gray>| <gray>Matches: <white>" + filtered.size();
        }

        List<ActionButton> actions = new ArrayList<>(filtered.size() + 1);
        actions.add(ActionButton.builder(TextUtil.colorize("<aqua>Search"))
                .tooltip(TextUtil.colorize("<gray>Filter blocks by name"))
                .width(BUTTON_WIDTH)
                .action(DialogAction.customClick(
                        (response, audience) -> {
                            if (audience instanceof Player p) {
                                String nextQuery = response.getText(SEARCH_KEY);
                                open(p, title, materials, current, nextQuery != null ? nextQuery : "", onSelect, onBack);
                            }
                        },
                        SINGLE_USE))
                .build());

        for (Material material : filtered) {
            String formatted = Utilities.getFormattedName(material.name());
            boolean selected = material == current;
            String label = formatBlockLabel(material, selected);
            String tooltip = selected
                    ? "<green>Currently selected"
                    : "<gray>Click to select <white>" + formatted;
            actions.add(ActionButton.builder(TextUtil.colorize(label))
                    .tooltip(TextUtil.colorize(tooltip))
                    .width(BUTTON_WIDTH)
                    .action(DialogAction.customClick(
                            (response, audience) -> {
                                if (audience instanceof Player p) {
                                    onSelect.accept(p, material);
                                }
                            },
                            SINGLE_USE))
                    .build());
        }

        ActionButton backButton = ActionButton.builder(TextUtil.colorize("<red>Back"))
                .width(150)
                .action(DialogAction.customClick(
                        (response, audience) -> {
                            if (audience instanceof Player p) {
                                onBack.accept(p);
                            }
                        },
                        SINGLE_USE))
                .build();

        DialogBase base = DialogBase.builder(TextUtil.colorize(title))
                .canCloseWithEscape(true)
                .afterAction(DialogBase.DialogAfterAction.CLOSE)
                .body(List.of(DialogBody.plainMessage(TextUtil.colorize(statusLine))))
                .inputs(List.of(DialogInput.text(SEARCH_KEY, Component.text("Search"))
                        .initial(trimmedQuery)
                        .maxLength(64)
                        .build()))
                .build();

        DialogType type = DialogType.multiAction(actions)
                .columns(COLUMNS)
                .exitAction(backButton)
                .build();

        player.showDialog(Dialog.create(factory -> factory.empty().base(base).type(type)));
    }

    private List<Material> getFullBlocks() {
        if (cachedFullBlocks == null) {
            cachedFullBlocks = Arrays.stream(Material.values())
                    .filter(BlockPickerDialog::isSelectableBlock)
                    .filter(BlockPickerDialog::isFullUninteractableBlock)
                    .sorted(Comparator.comparing(m -> Utilities.getFormattedName(m.name())))
                    .toList();
        }
        return cachedFullBlocks;
    }

    private List<Material> getGlassBlocks() {
        if (cachedGlassBlocks == null) {
            cachedGlassBlocks = Arrays.stream(Material.values())
                    .filter(BlockPickerDialog::isSelectableBlock)
                    .filter(BlockPickerDialog::isGlassBlock)
                    .sorted(Comparator.comparing(m -> Utilities.getFormattedName(m.name())))
                    .toList();
        }
        return cachedGlassBlocks;
    }

    String formatBlockLabel(@NotNull Material material, boolean selected) {
        String sprite = spriteTag(material);
        String formatted = Utilities.getFormattedName(material.name());
        return "<white>" + sprite + (selected ? " <green>" : " ") + formatted;
    }

    String spriteTag(@NotNull Material material) {
        return resolveSpriteTag(material.name().toLowerCase(Locale.ROOT));
    }

    String resolveSpriteTag(@NotNull String key) {
        String direct = SPRITE_TAGS.get(key);
        if (direct != null) {
            return direct;
        }

        String normalized = key.startsWith("waxed_") ? key.substring("waxed_".length()) : key;
        String unwaxed = SPRITE_TAGS.get(normalized);
        if (unwaxed != null) {
            return unwaxed;
        }

        if (normalized.endsWith("_wood")) {
            String mapped = SPRITE_TAGS.get(normalized.substring(0, normalized.length() - "_wood".length()) + "_log");
            if (mapped != null) return mapped;
        }
        if (normalized.endsWith("_hyphae")) {
            String mapped = SPRITE_TAGS.get(normalized.substring(0, normalized.length() - "_hyphae".length()) + "_stem");
            if (mapped != null) return mapped;
        }

        return "<sprite:block/" + normalized + ">";
    }

    private Map<String, String> loadSpriteTags() {
        Map<String, String> tags = new HashMap<>();
        try (InputStream stream = BlockPickerDialog.class.getResourceAsStream("/block-sprites.properties")) {
            if (stream == null) {
                return Map.of();
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String trimmed = line.trim();
                    if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                        continue;
                    }
                    int eq = trimmed.indexOf('=');
                    int pipe = trimmed.indexOf('|', eq + 1);
                    if (eq <= 0 || pipe <= eq + 1 || pipe >= trimmed.length() - 1) {
                        continue;
                    }
                    String key = trimmed.substring(0, eq);
                    String atlas = trimmed.substring(eq + 1, pipe);
                    String sprite = trimmed.substring(pipe + 1);
                    String tag = "blocks".equals(atlas)
                            ? "<sprite:" + sprite + ">"
                            : "<sprite:" + atlas + ":" + sprite + ">";
                    tags.put(key, tag);
                }
            }
        } catch (IOException ignored) {
            return Map.of();
        }
        return Map.copyOf(tags);
    }

    boolean isSelectableBlock(@NotNull Material material) {
        return !material.isLegacy() && material.isBlock() && material.isItem() && !material.isAir();
    }

    boolean isFullUninteractableBlock(@NotNull Material material) {
        return (material.isOccluding() || isGlassBlock(material) || material == Material.BARRIER)
                && !isInteractableFullBlock(material);
    }

    boolean isInteractableFullBlock(@NotNull Material material) {
        return INTERACTABLE_FULL_BLOCKS.contains(material);
    }

    boolean isGlassBlock(@NotNull Material material) {
        if (material.isLegacy()) {
            return false;
        }
        String name = material.name();
        return name.equals("GLASS") || name.endsWith("_GLASS");
    }

    List<Material> filterMaterials(@NotNull List<Material> materials, @Nullable String query) {
        if (query == null || query.isBlank()) {
            return materials;
        }
        String[] tokens = query.trim().toLowerCase(Locale.ROOT).split("[\\s_]+");
        return materials.stream()
                .filter(material -> {
                    String lowerName = material.name().toLowerCase(Locale.ROOT);
                    for (String token : tokens) {
                        if (!token.isEmpty() && !lowerName.contains(token)) {
                            return false;
                        }
                    }
                    return true;
                })
                .toList();
    }
}
