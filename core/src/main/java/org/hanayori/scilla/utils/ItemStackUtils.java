package org.hanayori.scilla.utils;

import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import lombok.experimental.UtilityClass;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ItemType;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionType;
import org.jetbrains.annotations.Contract;

import java.util.List;
import java.util.Objects;

@UtilityClass
public class ItemStackUtils {

    public ItemStack of(Material material) {
        return of(material, 1);
    }

    public ItemStack of(Material material, int amount) {
        Objects.requireNonNull(material, "Material cannot be null");
        return new ItemStack(material, amount);
    }

    public ItemStack of(Block block) {
        return of(block, 1);
    }

    public ItemStack of(Block block, int amount) {
        return new ItemStack(block.getType(), amount);
    }

    @Contract("null -> true")
    public boolean isNull(ItemStack item) {
        return item == null || item.getType().isAir() || item.getAmount() < 1;
    }

    public boolean isSimilar(ItemStack item1, ItemStack item2) {
        if (item1 == null || item2 == null) {
            return false;
        }
        if (item1.getType() != Material.POTION) {
            return item1.getType() == item2.getType();
        }
        if (item2.getType() != Material.POTION) {
            return false;
        }

        PotionType potion1 = getPotionEffect(item1);
        PotionType potion2 = getPotionEffect(item2);
        return potion1 != null && potion1 == potion2;
    }

    public PotionType getPotionEffect(ItemStack item) {
        if (item == null || !(item.getItemMeta() instanceof PotionMeta meta)) {
            return null;
        }
        return meta.getBasePotionType();
    }

    public ItemStack fromRecipeChoice(RecipeChoice choice) {
        if (choice instanceof RecipeChoice.ExactChoice exact) {
            List<ItemStack> choices = exact.getChoices();
            return choices.isEmpty() ? null : choices.getFirst().clone();
        }
        if (choice instanceof RecipeChoice.MaterialChoice material) {
            List<Material> choices = material.getChoices();
            return choices.isEmpty() ? null : ItemStack.of(choices.getFirst());
        }
        if (choice instanceof RecipeChoice.ItemTypeChoice itemType) {
            return itemType.itemTypes().resolve(RegistryAccess.registryAccess().getRegistry(RegistryKey.ITEM)).stream()
                    .findFirst()
                    .map(ItemType::createItemStack)
                    .orElse(null);
        }
        return null;
    }
}
