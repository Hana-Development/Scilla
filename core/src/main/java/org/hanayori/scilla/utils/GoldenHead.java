package org.hanayori.scilla.utils;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.Consumable;
import io.papermc.paper.datacomponent.item.consumable.ConsumeEffect;
import io.papermc.paper.datacomponent.item.consumable.ItemUseAnimation;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.components.FoodComponent;
import org.bukkit.potion.PotionEffect;
import org.hanayori.aster.component.DependsOn;
import org.hanayori.aster.component.PostInit;
import org.hanayori.aster.component.Service;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.config.ConfigService;
import org.hanayori.scilla.config.impl.MainConfig;

import java.util.List;
import java.util.Objects;

@DependsOn(ConfigService.class)
@Service
@RequiredArgsConstructor
public class GoldenHead {

    private static ItemStack cachedItem;

    private final MainConfig mainConfig;

    public static ItemStack getItem() {
        return cachedItem.clone();
    }

    public static boolean isGoldenHead(ItemStack item) {
        return item != null && cachedItem != null && cachedItem.isSimilar(item);
    }

    @PostInit
    public void onPostInit() {
        var config = mainConfig.getHealing().getGoldenHead();
        Material material = config.getMaterial();

        ItemBuilder builder;
        if (material == Material.PLAYER_HEAD && config.getSkinUrl() != null) {
            builder = ItemBuilder.of(Utilities.createSkull(config.getSkinUrl()));
        } else {
            builder = ItemBuilder.of(material);
        }

        ItemStack tempItem = builder.name(config.getName()).build();

        Objects.requireNonNull(tempItem, "Failed to create a GoldenHead");

        applyConsumable(tempItem, config.getTime(), config.getPotionEffects());

        cachedItem = tempItem;
    }

    @SuppressWarnings("UnstableApiUsage")
    public static void applyConsumable(ItemStack item, float time, List<PotionEffect> effects) {
        item.editMeta(meta -> {
            if (!meta.hasFood()) {
                FoodComponent food = meta.getFood();
                food.setCanAlwaysEat(true);
                food.setNutrition(4);
                food.setSaturation(9.6F);
                meta.setFood(food);
            }
        });

        item.setData(
                DataComponentTypes.CONSUMABLE,
                Consumable.consumable()
                        .consumeSeconds(time)
                        .animation(ItemUseAnimation.EAT)
                        .hasConsumeParticles(true)
                        .addEffect(ConsumeEffect.applyStatusEffects(effects, 1))
                        .build());
    }
}
