package org.hanayori.scilla.command.impl;

import org.hanayori.scilla.utils.Message;

import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MenuType;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.ShapelessRecipe;
import org.hanayori.aster.command.CommandActor;
import org.hanayori.aster.command.annotation.Command;
import org.hanayori.aster.component.Service;
import org.hanayori.aster.schedule.Schedulers;
import org.hanayori.scilla.api.customitem.CustomItem;
import org.hanayori.scilla.api.customitem.ICustomItemRegistry;
import org.hanayori.scilla.utils.ItemStackUtils;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CraftCommand {

    private final ICustomItemRegistry customItemRegistry;

    @SuppressWarnings("UnstableApiUsage")
    @Command({"craft", "itemcraft", "craftitem"})
    public void onCommand(CommandActor actor, CustomItem item) {
        Player player = actor.asPlayer();
        Recipe foundRecipe = null;
        for (Recipe recipe : item.getRecipes()) {
            if (customItemRegistry.isCanCraft(player, recipe, null, false)) {
                foundRecipe = recipe;
                break;
            }
        }

        if (foundRecipe == null) {
            player.sendRichMessage(Message.CUSTOM_CRAFT_NOT_ENOUGH_ITEMS);
            return;
        }

        InventoryView view = MenuType.CRAFTING.create(player, Component.text("Crafting"));
        player.openInventory(view);

        Inventory inventory = view.getTopInventory();
        ItemStack[] contents = player.getInventory().getContents();
        if (foundRecipe instanceof ShapedRecipe shapedRecipe) {
            Map<Character, RecipeChoice> choiceMap = shapedRecipe.getChoiceMap();
            String[] shape = shapedRecipe.getShape();

            for (int i = 0; i < shape.length; i++) {
                String row = shape[i];

                for (int j = 0; j < row.length(); j++) {
                    char key = row.charAt(j);
                    ItemStack required = ItemStackUtils.fromRecipeChoice(choiceMap.get(key));
                    if (ItemStackUtils.isNull(required)) {
                        continue;
                    }

                    int craftingSlot = i * 3 + j + 1;

                    for (int k = 0; k < contents.length; k++) {
                        ItemStack content = contents[k];
                        if (content == null) {
                            continue;
                        }

                        if (ItemStackUtils.isSimilar(content, required)
                                && !customItemRegistry.isCustomItem(content)) {
                            ItemStack input = content.clone();
                            input.setAmount(1);
                            inventory.setItem(craftingSlot, input);

                            if (content.getAmount() == 1) {
                                player.getInventory().setItem(k, null);
                            } else {
                                content.setAmount(content.getAmount() - 1);
                            }
                            break;
                        }
                    }
                }
            }

        } else if (foundRecipe instanceof ShapelessRecipe shapelessRecipe) {
            List<RecipeChoice> choices = shapelessRecipe.getChoiceList();
            int craftingSlot = 1;

            for (RecipeChoice choice : choices) {
                ItemStack ingredient = ItemStackUtils.fromRecipeChoice(choice);
                if (ItemStackUtils.isNull(ingredient)) {
                    continue;
                }

                int requiredAmount = Math.max(1, ingredient.getAmount());
                for (int i = 0; i < requiredAmount; i++) {
                    for (int j = 0; j < contents.length; j++) {
                        ItemStack content = contents[j];
                        if (content == null) {
                            continue;
                        }

                        if (ItemStackUtils.isSimilar(content, ingredient)
                                && !customItemRegistry.isCustomItem(content)) {
                            ItemStack input = content.clone();
                            input.setAmount(1);
                            inventory.setItem(craftingSlot++, input);

                            if (content.getAmount() == 1) {
                                player.getInventory().setItem(j, null);
                            } else {
                                content.setAmount(content.getAmount() - 1);
                            }
                            break;
                        }
                    }
                }
            }
        }

        Schedulers.getGlobalScheduler().runLater(player::updateInventory, 5L);
    }
}
