package org.hanayori.scilla.customitem;

import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.ShapelessRecipe;
import org.hanayori.scilla.Scilla;
import org.hanayori.scilla.api.customitem.CustomItem;
import org.hanayori.scilla.api.customitem.ICustomItemRecipeCreator;
import org.hanayori.scilla.api.customitem.ICustomItemRegistry;

import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

@RequiredArgsConstructor
public class CustomItemRecipeCreatorImpl implements ICustomItemRecipeCreator {

    private final ICustomItemRegistry customItemRegistry;
    private final CustomItem customItem;
    private final AtomicInteger recipeCounter = new AtomicInteger(0);

    @Override
    public Recipe createShaped(String shape, Map<Character, Object> ingredients) {
        if (shape.length() != 9) {
            throw new IllegalArgumentException("Invalid shape length: " + customItem.getId());
        }

        return shaped(generateNamespace(), customItemRegistry.createResult(customItem), shape, ingredients);
    }

    @Override
    public Recipe createShapeless(Map<Object, Integer> ingredients) {
        ShapelessRecipe recipe = new ShapelessRecipe(
                new NamespacedKey(Scilla.getInstance(), generateNamespace()),
                customItemRegistry.createResult(customItem));

        ingredients.forEach((ingredient, count) -> {
            RecipeChoice choice = toChoice(ingredient);
            for (int i = 0; i < count; i++) {
                recipe.addIngredient(choice);
            }
        });

        return recipe;
    }

    public static ShapedRecipe shaped(
            String namespace, ItemStack result, String shape, Map<Character, Object> ingredients) {
        ShapedRecipe recipe = new ShapedRecipe(new NamespacedKey(Scilla.getInstance(), namespace), result);
        recipe.shape(shape.substring(0, 3), shape.substring(3, 6), shape.substring(6));
        ingredients.forEach((key, ingredient) -> recipe.setIngredient(key, toChoice(ingredient)));
        return recipe;
    }

    private static RecipeChoice toChoice(Object ingredient) {
        ItemStack item = switch (ingredient) {
            case ItemStack itemStack -> itemStack.clone();
            case Material material -> new ItemStack(material);
            case null -> throw new IllegalArgumentException("Ingredient object cannot be null.");
            default ->
                throw new IllegalArgumentException(
                        "Unsupported ingredient type: " + ingredient.getClass().getName());
        };

        return RecipeChoice.exactChoice(item);
    }

    private String generateNamespace() {
        int count = recipeCounter.getAndIncrement();
        return count == 0 ? customItem.getId() : customItem.getId() + "-" + count;
    }
}
