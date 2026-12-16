package org.hanayori.scilla.provider.menus.user.recipes;

import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.ShapelessRecipe;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.aster.menu.MenuView;
import org.hanayori.scilla.api.customitem.CustomItem;
import org.hanayori.scilla.provider.menus.MenuItem;
import org.hanayori.scilla.provider.menus.ScillaMenu;
import org.hanayori.scilla.utils.ItemStackUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
public class RecipeMenu extends ScillaMenu {

    private static final int[] CRAFTING_SLOTS = {11, 12, 13, 20, 21, 22, 29, 30, 31};
    private static final int SLOT_OUTPUT = 24;
    private static final int SLOT_SHAPELESS_INFO = 18;
    private static final int SLOT_BACK = 49;
    private final CustomItem customItem;

    @Override
    public Component getTitle(Player player) {
        return Component.text(customItem.getName());
    }

    @Override
    public int getRows(Player player) {
        return 6;
    }

    @Override
    public Map<Integer, MenuItem> getButtons(Player player, MenuView view) {
        Map<Integer, MenuItem> slots = new HashMap<>();

        List<Recipe> recipes = customItem.getRecipes();
        if (recipes.isEmpty()) {
            slots.put(
                    SLOT_OUTPUT,
                    MenuItem.of(ItemBuilder.of(Material.BARRIER)
                            .name("<red>No Recipe Found")
                            .lore("<gray>This item has no registered recipe.")
                            .build()));
        } else {
            Recipe recipe = recipes.getFirst();
            if (recipe instanceof ShapedRecipe shaped) {
                handleShapedRecipe(slots, shaped);
            } else if (recipe instanceof ShapelessRecipe shapeless) {
                handleShapelessRecipe(slots, shapeless);
            }
        }

        slots.put(SLOT_OUTPUT, MenuItem.of(customItem.getItem(), false));

        slots.put(
                SLOT_BACK,
                MenuItem.of(ItemBuilder.of(Material.REDSTONE).name("<red>Back").build(), (clickedPlayer, clickType) -> {
                    playClick(clickedPlayer);
                    new ItemRecipeMenu().open(clickedPlayer);
                }));

        return slots;
    }

    private void handleShapedRecipe(Map<Integer, MenuItem> slots, ShapedRecipe recipe) {
        Map<Character, RecipeChoice> choiceMap = recipe.getChoiceMap();
        int index = 0;
        for (String row : recipe.getShape()) {
            for (char c : row.toCharArray()) {
                ItemStack ingredient = ItemStackUtils.fromRecipeChoice(choiceMap.get(c));
                slots.put(
                        CRAFTING_SLOTS[index],
                        MenuItem.of(
                                ingredient != null ? ingredient : new ItemStack(Material.AIR),
                                (player, clickType) -> player.getInventory().addItem(ingredient),
                                false));
                index++;
            }
        }
    }

    private void handleShapelessRecipe(Map<Integer, MenuItem> slots, ShapelessRecipe recipe) {
        int index = 0;
        for (RecipeChoice choice : recipe.getChoiceList()) {
            ItemStack ingredient = ItemStackUtils.fromRecipeChoice(choice);
            if (ingredient == null) continue;
            int amount = Math.max(1, ingredient.getAmount());
            for (int i = 0; i < amount && index < CRAFTING_SLOTS.length; i++, index++) {
                slots.put(
                        CRAFTING_SLOTS[index],
                        MenuItem.of(
                                ingredient,
                                (player, clickType) -> player.getInventory().addItem(ingredient),
                                false));
            }
        }

        while (index < CRAFTING_SLOTS.length) {
            slots.put(CRAFTING_SLOTS[index], MenuItem.of(new ItemStack(Material.AIR)));
            index++;
        }

        slots.put(
                SLOT_SHAPELESS_INFO,
                MenuItem.of(ItemBuilder.of(Material.REDSTONE_TORCH)
                        .name("<red>Shapeless Recipe")
                        .enchant(Enchantment.UNBREAKING, 1)
                        .lore("<gray>This item is a shapeless recipe,", "<gray>meaning you can craft it", "<gray>in any shape.")
                        .build()));
    }
}
