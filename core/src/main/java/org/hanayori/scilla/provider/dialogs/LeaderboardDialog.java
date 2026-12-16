package org.hanayori.scilla.provider.dialogs;

import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.kyori.adventure.text.event.ClickCallback;
import net.kyori.adventure.text.event.ClickEvent;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.hanayori.aster.dialog.DialogBuilder;
import org.hanayori.aster.dialog.line.DialogLine;
import org.hanayori.aster.util.text.TextUtil;
import org.hanayori.scilla.profile.Profile;
import org.hanayori.scilla.profile.ProfileRepository;
import org.hanayori.scilla.profile.ProfileService;
import org.hanayori.scilla.profile.StatType;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

@Slf4j
@UtilityClass
@SuppressWarnings("UnstableApiUsage")
public class LeaderboardDialog {

    private final Sound CLICK_SOUND = Sound.sound(Key.key("block.note_block.bit"), Sound.Source.BLOCK, 1F, 1F);

    public void openCategories(
            @NotNull Audience audience,
            @NotNull ProfileRepository profileRepository,
            @NotNull ProfileService profileService) {
        List<ActionButton> buttons = new ArrayList<>();
        for (StatType statType : StatType.values()) {
            buttons.add(button(
                    "<#74D2ED>" + statType.getDisplayName(),
                    "<gray>Click to view",
                    a -> open(a, statType, profileRepository, b -> openCategories(b, profileRepository, profileService))));
        }
        buttons.add(button(
                "<yellow>Your Stats",
                "<gray>Click to view your stats",
                a -> {
                    if (a instanceof Player player) {
                        Profile profile = profileService.getProfile(player.getUniqueId());
                        if (profile != null) {
                            StatsDialog.open(player, profile, b -> openCategories(b, profileRepository, profileService));
                        }
                    }
                }));

        DialogBase base = DialogBase.builder(TextUtil.colorize("Leaderboards"))
                .body(List.of(DialogBody.plainMessage(TextUtil.colorize("<#74D2ED>Select Leaderboard"))))
                .build();
        DialogType type = DialogType.multiAction(buttons)
                .columns(2)
                .exitAction(ActionButton.create(TextUtil.colorize("<red>Close"), null, 150, null))
                .build();
        audience.showDialog(Dialog.create(factory -> factory.empty().base(base).type(type)));
    }

    /**
     * @param back reopened by the Back button and ESC
     */
    public void open(
            @NotNull Audience audience,
            @NotNull StatType statType,
            @NotNull ProfileRepository profileRepository,
            @NotNull Consumer<Audience> back) {
        profileRepository.findTop(statType, 10).thenAccept(topList -> {
            List<DialogLine> dialogLines = createDialogLines(topList, statType);

            DialogBuilder builder = DialogBuilder.of("<#74D2ED>" + statType.getDisplayName() + " Leaderboard");
            dialogLines.forEach(builder::line);
            // Sole button becomes the notice's exit action, so ESC goes back too
            builder.button("<red>Back", back::accept);
            audience.showDialog(builder.build());
        }).exceptionally(ex -> {
            log.error("Failed to load {} leaderboards.", statType.getDisplayName(), ex);
            if (audience instanceof CommandSender sender) {
                sender.sendRichMessage("<red>Failed to load leaderboards. Please try again later.");
            }
            return null;
        });
    }

    private ActionButton button(String label, String tooltip, ClickCallback<Audience> onClick) {
        return ActionButton.create(
                TextUtil.colorize(label),
                TextUtil.colorize(tooltip),
                150,
                DialogAction.staticAction(ClickEvent.callback(audience -> {
                    audience.playSound(CLICK_SOUND);
                    onClick.accept(audience);
                })));
    }

    private @NotNull List<DialogLine> createDialogLines(List<Profile> topList, StatType statType) {
        List<DialogLine> dialogLines = new ArrayList<>();

        for (int i = 0; i < 10; i++) {
            int rank = i + 1;

            String rankColor = switch (rank) {
                case 1 -> "<#FFD700>";
                case 2 -> "<#C0C0C0>";
                case 3 -> "<#CD7F32>";
                default -> "<#41C3E0>";
            };

            if (i < topList.size()) {
                Profile profile = topList.get(i);
                String name = profile.getName() != null ? profile.getName() : "Unknown";
                int value = profile.getStats(statType).getAmount();
                dialogLines.add(DialogLine.of(
                        rankColor + "#" + rank + "<reset> <head:" + name + "> <white>" + name
                                + " <gray>- <white>" + String.format("%,d", value) + " " + statType.getUnit()));
            } else {
                dialogLines.add(DialogLine.of(
                        rankColor + "#" + rank + "<reset> <head:entity/player/slim/alex> <gray>--- <dark_gray>- <gray>--- "
                                + statType.getUnit()));
            }
        }

        return dialogLines;
    }
}
