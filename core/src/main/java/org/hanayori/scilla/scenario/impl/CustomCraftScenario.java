package org.hanayori.scilla.scenario.impl;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.event.player.PlayerBucketFillEvent;
import org.bukkit.inventory.CraftingInventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.ShapelessRecipe;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.Scilla;
import org.hanayori.scilla.api.customitem.CraftLimit;
import org.hanayori.scilla.api.customitem.CustomItem;
import org.hanayori.scilla.api.customitem.ICustomItemRegistry;
import org.hanayori.scilla.api.event.ScillaCustomItemCraftEvent;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.scenario.ScenarioService;
import org.hanayori.scilla.scenario.annotations.IncompatibleWith;
import org.hanayori.scilla.utils.ItemStackUtils;
import org.hanayori.scilla.utils.PlayerUtils;
import org.hanayori.aster.util.text.TextUtil;
import org.hanayori.scilla.utils.Utilities;
import org.hanayori.scilla.utils.chat.message.MessageUtils;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

@SuppressWarnings("deprecation")
@IncompatibleWith({BarebonesScenario.class, GoldRushScenario.class})
public class CustomCraftScenario extends Scenario {

    private boolean isRecipeRegistered = false;

    @Override
    public String getName() {
        return "Custom Craft";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.CRAFTING_TABLE)
                .name("<#74D2ED>" + getName())
                .lore("<gray>Added Custom Craft to the game!", "<gray>You can view the recipes by /recipes")
                .build();
    }

    @EventHandler
    public void handlePrepareCraft(PrepareItemCraftEvent event) {
        ICustomItemRegistry customItemRegistry = Scilla.getService(ICustomItemRegistry.class);
        ItemStack result = event.getInventory().getResult();
        CustomItem item = customItemRegistry.getCustomItem(result);
        if (item == null) return;

        InventoryView view = event.getView();
        Player player = (Player) view.getPlayer();
        if (!isCanCraft(player, item)) {
            event.getInventory().setResult(null);
            player.sendRichMessage("<red>You already reached the limit of this craft!");
            return;
        }

        boolean cancel = false;
        CraftingInventory inventory = event.getInventory();
        for (ItemStack matrix : inventory.getMatrix()) {
            if (customItemRegistry.isCustomItem(matrix)) {
                cancel = true;
                break;
            }
        }

        if (cancel) {
            event.getInventory().setResult(null);
        }
    }

    @EventHandler
    public void handleCraftItem(InventoryClickEvent event) {
        if (event.getClickedInventory() instanceof CraftingInventory inventory) {
            if (event.getSlotType() != InventoryType.SlotType.RESULT) return;

            ItemStack craftedItem = event.getCurrentItem();
            if (ItemStackUtils.isNull(craftedItem)) return;

            ICustomItemRegistry customItemRegistry = Scilla.getService(ICustomItemRegistry.class);
            Player player = (Player) event.getWhoClicked();
            CustomItem item = customItemRegistry.getCustomItem(craftedItem);
            if (item == null) return;

            if (!isCanCraft(player, item)) {
                event.setCancelled(true);
                return;
            }

            ItemStack[] matrix = inventory.getMatrix();
            int size = matrix.length;
            int amount = 100;
            for (int i = 0; i < size; i++) {
                ItemStack itemStack = inventory.getMatrix()[i];
                if (ItemStackUtils.isNull(itemStack)) {
                    continue;
                }

                amount = Math.min(itemStack.getAmount(), amount);
            }

            CraftLimit limit = item.getCraftLimit();
            int maxCraft = limit.getAmount();
            if (limit.isUnique()) {
                PlayerUtils.playSound(Sound.UI_TOAST_CHALLENGE_COMPLETE, Sound.ENTITY_ENDER_DRAGON_DEATH);
                Utilities.broadcast("<#74D2ED>" + player.getName() + "<#607B89> has crafted the <#74D2ED>"
                        + item.getName() + "<#607B89>! This item cannot be crafted again!");

                maxCraft = 1;
            }

            int craftedAmount = item.getPlayerCrafts().getOrDefault(player.getUniqueId(), 0);
            int toCraftAmount = craftedAmount + amount;
            if (toCraftAmount > maxCraft) {
                amount = maxCraft - craftedAmount;
                toCraftAmount = maxCraft;
            }

            ItemStack result = item.getItem().hasItemMeta() ? customItemRegistry.createResult(item) : item.getItem();
            ScillaCustomItemCraftEvent calledEvent = new ScillaCustomItemCraftEvent(player, item, result, false);
            Bukkit.getServer().getPluginManager().callEvent(calledEvent);

            if (calledEvent.isCancelled()) return;

            item.getPlayerCrafts().put(player.getUniqueId(), toCraftAmount);
            player.sendRichMessage("<green>You crafted <white>" + item.getName() + "<#607B89> (" + toCraftAmount + "/"
                    + maxCraft + ")");

            if (item.isRemoveResult()
                    || event.getClick().isKeyboardClick()
                    || event.getClick().isShiftClick()) {
                event.setCurrentItem(null);

                ItemStack[] newMatrix = new ItemStack[size];
                for (int i = 0; i < size; i++) {
                    ItemStack itemStack = matrix[i];
                    if (itemStack == null || itemStack.getAmount() == amount) {
                        if (itemStack != null && itemStack.getType().name().endsWith("_BUCKET")) {
                            newMatrix[i] = new ItemStack(Material.BUCKET);
                        } else {
                            newMatrix[i] = null;
                        }
                    } else {
                        ItemStack newItem = itemStack.clone();
                        newItem.setAmount(newItem.getAmount() - amount);
                        newMatrix[i] = newItem;
                    }
                }

                inventory.setMatrix(newMatrix);

                if (item.isRemoveResult()) return;

                for (int i = 0; i < amount; i++) {
                    player.getInventory().addItem(calledEvent.getResult());
                }

                event.setCancelled(true);
            } else {
                event.setCurrentItem(calledEvent.getResult());
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void handleEntityPickup(EntityPickupItemEvent event) {
        if (event.isCancelled() || !(event.getEntity() instanceof Player player)) return;

        if (player.getInventory().firstEmpty() == -1) return;

        Item item = event.getItem();
        ItemStack itemStack = item.getItemStack();
        check(player, itemStack);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void handlePlayerBucket(PlayerBucketFillEvent event) {
        if (event.isCancelled()) return;

        Player player = event.getPlayer();
        check(player, event.getItemStack());
    }

    private void check(Player player, ItemStack itemStack) {
        if (Scilla.getService(ScenarioService.class).isEnabled("Companion Bench")) return;

        ICustomItemRegistry customItemRegistry = Scilla.getService(ICustomItemRegistry.class);
        List<Recipe> recipes = customItemRegistry.findCraftableRecipes(player, itemStack, false);
        List<Recipe> updateRecipes = customItemRegistry.findCraftableRecipes(player, itemStack, true);

        Set<ItemStack> recipeResults = new HashSet<>();
        for (Recipe recipe : recipes) {
            recipeResults.add(recipe.getResult());
        }

        updateRecipes.removeIf(updateRecipe -> recipeResults.contains(updateRecipe.getResult()));

        for (Recipe recipe : updateRecipes) {
            CustomItem craft = customItemRegistry.getCustomItem(recipe.getResult());
            if (craft == null) {
                continue;
            }

            if (isCanCraft(player, craft)) {
                PlayerUtils.playSound(player, Sound.ENTITY_EXPERIENCE_ORB_PICKUP);

                Component component = Component.text()
                        .appendSpace()
                        .appendNewline()
                        .append(TextUtil.colorize(
                                MessageUtils.centeredMessage("<white>You have all the items")))
                        .appendNewline()
                        .append(TextUtil.colorize(
                                MessageUtils.centeredMessage("<white>to craft a " + craft.getName())))
                        .appendNewline()
                        .append(TextUtil.colorize(MessageUtils.centeredMessage(
                                "<#74D2ED><bold>CLICK HERE</bold> <white>to craft it!")))
                        .clickEvent(ClickEvent.runCommand("/itemcraft " + craft.getId()))
                        .hoverEvent(HoverEvent.showText(
                                Component.text("Click to craft " + craft.getName(), NamedTextColor.YELLOW)))
                        .asComponent();

                player.sendMessage(component);
            }
        }
    }

    private boolean isCanCraft(Player player, CustomItem customItem) {
        CraftLimit limit = customItem.getCraftLimit();

        if (limit.isUnique()) {
            return customItem.getPlayerCrafts().isEmpty();
        } else {
            return customItem.getPlayerCrafts().getOrDefault(player.getUniqueId(), 0) < limit.getAmount();
        }
    }

    @Override
    public void onEnable() {
        if (!isRecipeRegistered) {
            isRecipeRegistered = true;
            ICustomItemRegistry customItemRegistry = Scilla.getService(ICustomItemRegistry.class);
            for (CustomItem customItem : customItemRegistry.getCustomItems().values()) {
                customItem.getRecipes().forEach(recipe -> {
                    if (recipe instanceof ShapedRecipe shapedRecipe) {
                        boolean hasPotion = shapedRecipe.getIngredientMap().values().stream()
                                .filter(Objects::nonNull)
                                .anyMatch(item -> item.getType() == Material.POTION);

                        if (hasPotion) {
                            Map<Character, Object> ingredientMap = new HashMap<>();

                            for (Map.Entry<Character, ItemStack> entry :
                                    shapedRecipe.getIngredientMap().entrySet()) {
                                ItemStack item = entry.getValue();
                                if (item == null) continue;

                                ingredientMap.put(entry.getKey(), item);
                            }

                            Recipe fixedRecipe = customItemRegistry
                                    .getCustomItemRecipeCreator(customItem)
                                    .createShaped(String.join("", shapedRecipe.getShape()), ingredientMap);

                            Bukkit.addRecipe(fixedRecipe);
                        } else {
                            Bukkit.addRecipe(shapedRecipe);
                        }

                    } else if (recipe instanceof ShapelessRecipe shapelessRecipe) {
                        boolean hasPotion = shapelessRecipe.getIngredientList().stream()
                                .anyMatch(item -> item.getType() == Material.POTION);

                        if (hasPotion) {
                            Map<Object, Integer> ingredientMap = new HashMap<>();

                            for (ItemStack ingredient : shapelessRecipe.getIngredientList()) {
                                ingredientMap.put(ingredient, ingredient.getAmount());
                            }

                            Recipe fixedRecipe = customItemRegistry
                                    .getCustomItemRecipeCreator(customItem)
                                    .createShapeless(ingredientMap);

                            Bukkit.addRecipe(fixedRecipe);
                        } else {
                            Bukkit.addRecipe(shapelessRecipe);
                        }
                    }
                });
            }
        }
    }

    @Override
    public void onDisable() {
        Bukkit.getServer().resetRecipes();
        isRecipeRegistered = false;
    }
}
