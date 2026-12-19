package org.hanayori.scilla.ui.menu.staff;

import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.aster.menu.MenuView;
import org.hanayori.aster.schedule.Schedulers;
import org.hanayori.scilla.ui.menu.MenuItem;
import org.hanayori.scilla.ui.menu.ScillaMenu;
import org.hanayori.scilla.utils.ItemStackUtils;
import org.hanayori.scilla.utils.PlayerUtils;
import org.hanayori.scilla.utils.Utilities;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.AccessLevel;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class InspectMenu extends ScillaMenu {

    private static final int SLOT_HELMET = 36;
    private static final int SLOT_CHESTPLATE = 37;
    private static final int SLOT_LEGGINGS = 38;
    private static final int SLOT_BOOTS = 39;
    private static final int SLOT_OFFHAND = 40;
    private static final int SLOT_POTIONS = 41;
    private static final int SLOT_LEVEL = 42;
    private static final int SLOT_HEALTH = 43;
    private static final int SLOT_FOOD = 44;
    private final Player target;
    private final Map<Integer, MenuItem> buttons = new HashMap<>();

    /** Reads the target on its own thread, then opens the menu on the viewer's. */
    public static void open(Player viewer, Player target) {
        InspectMenu menu = new InspectMenu(target);
        Schedulers.getEntityScheduler(target)
                .execute(menu::readTarget)
                .thenRun(() -> Schedulers.getEntityScheduler(viewer).execute(() -> menu.open(viewer)));
    }

    @Override
    public Component getTitle(Player player) {
        return Component.text(target.getName() + "'s inventory");
    }

    @Override
    public int getRows(Player player) {
        return 5;
    }

    @Override
    public boolean isFilled(Player player) {
        return false;
    }

    @Override
    public Map<Integer, MenuItem> getButtons(Player player, MenuView view) {
        return buttons;
    }

    private void readTarget() {
        PlayerInventory inventory = target.getInventory();

        for (int i = 0; i < 36; i++) {
            putIfNotNull(buttons, i, inventory.getItem(i));
        }

        putIfNotNull(buttons, SLOT_HELMET, inventory.getHelmet());
        putIfNotNull(buttons, SLOT_CHESTPLATE, inventory.getChestplate());
        putIfNotNull(buttons, SLOT_LEGGINGS, inventory.getLeggings());
        putIfNotNull(buttons, SLOT_BOOTS, inventory.getBoots());

        putIfNotNull(buttons, SLOT_OFFHAND, inventory.getItem(EquipmentSlot.OFF_HAND));

        buttons.put(
                SLOT_POTIONS,
                MenuItem.of(ItemBuilder.of(Material.BLAZE_POWDER)
                        .name("<green>Active Potions")
                        .lore(
                                target.getActivePotionEffects().isEmpty()
                                        ? List.of("<red>Player doesn't have any", "<red>potion effects")
                                        : target.getActivePotionEffects().stream()
                                                .map(effect -> Utilities.getFormattedName(
                                                                effect.getType().getKey().getKey())
                                                        + " " + (effect.getAmplifier() + 1)
                                                        + " <gray>(<aqua>" + formatDuration(effect.getDuration())
                                                        + "<gray>)")
                                                .collect(Collectors.toList()))
                        .build()));

        buttons.put(
                SLOT_LEVEL,
                MenuItem.of(
                        ItemBuilder.of(target.getLevel() == 0 ? Material.GLASS_BOTTLE : Material.EXPERIENCE_BOTTLE)
                                .amount(getItemAmount(target.getLevel()))
                                .name("<aqua>Level <white>" + target.getLevel())
                                .build()));

        buttons.put(
                SLOT_HEALTH,
                MenuItem.of(ItemBuilder.of(Material.GLISTERING_MELON_SLICE)
                        .amount(getItemAmount((int) Math.round(target.getHealth())))
                        .name(String.format(
                                "<green>Health <white>%.1f/%.0f", target.getHealth(), PlayerUtils.getMaxHealth(target)))
                        .build()));

        buttons.put(
                SLOT_FOOD,
                MenuItem.of(ItemBuilder.of(Material.COOKED_BEEF)
                        .name("<gold>Food <white>" + target.getFoodLevel() + "/20")
                        .lore("<gray>Saturation: <white>" + target.getSaturation())
                        .build()));
    }

    private void putIfNotNull(Map<Integer, MenuItem> buttons, int slot, ItemStack item) {
        if (!ItemStackUtils.isNull(item)) {
            buttons.put(slot, MenuItem.of(item.clone(), false));
        }
    }

    private int getItemAmount(int value) {
        return Math.clamp(value, 1, 64);
    }

    private String formatDuration(int ticks) {
        int totalSeconds = ticks / 20;
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        return String.format("%d:%02d", minutes, seconds);
    }
}
