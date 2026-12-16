package org.hanayori.scilla.utils;

import com.destroystokyo.paper.profile.PlayerProfile;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.Consumable;
import io.papermc.paper.datacomponent.item.FoodProperties;
import io.papermc.paper.datacomponent.item.ResolvableProfile;
import io.papermc.paper.datacomponent.item.consumable.ConsumeEffect;
import io.papermc.paper.datacomponent.item.consumable.ItemUseAnimation;
import lombok.SneakyThrows;
import lombok.experimental.UtilityClass;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.profile.PlayerTextures;
import org.hanayori.aster.item.ItemBuilder;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

@UtilityClass
@SuppressWarnings("UnstableApiUsage")
public class GoldenHead {

    private final String DISPLAY_NAME = "<gold><bold>Golden Head</bold>";
    private final String SKIN_URL =
            "http://textures.minecraft.net/texture/2a26a2e579ad480e90f89ec04cda38e5662b95d113d6f2da34846f892ffc2e5b";
    private final float CONSUME_SECONDS = 0.8F;
    private final List<PotionEffect> EFFECTS = List.of(
            new PotionEffect(PotionEffectType.REGENERATION, 100, 2),
            new PotionEffect(PotionEffectType.ABSORPTION, 2400, 1));

    private ItemStack cachedItem;

    public ItemStack getItem() {
        if (cachedItem == null) {
            cachedItem = createItem();
        }
        return cachedItem.clone();
    }

    public boolean isGoldenHead(ItemStack item) {
        return item != null && cachedItem != null && cachedItem.isSimilar(item);
    }

    private ItemStack createItem() {
        ItemStack item = ItemBuilder.of(Material.HONEY_BOTTLE)
                .name(DISPLAY_NAME)
                .build();

        item.setData(DataComponentTypes.ITEM_MODEL, Material.PLAYER_HEAD.getKey());
        item.setData(DataComponentTypes.PROFILE, createProfile());
        item.unsetData(DataComponentTypes.USE_REMAINDER);
        item.setData(DataComponentTypes.MAX_STACK_SIZE, 64);
        item.setData(
                DataComponentTypes.FOOD,
                FoodProperties.food()
                        .canAlwaysEat(true)
                        .nutrition(4)
                        .saturation(9.6F)
                        .build());
        item.setData(
                DataComponentTypes.CONSUMABLE,
                Consumable.consumable()
                        .consumeSeconds(CONSUME_SECONDS)
                        .animation(ItemUseAnimation.EAT)
                        .hasConsumeParticles(true)
                        .addEffect(ConsumeEffect.applyStatusEffects(EFFECTS, 1.0F))
                        .build());

        return item;
    }

    @SneakyThrows
    private ResolvableProfile createProfile() {
        PlayerProfile profile = Bukkit.createProfile(
                UUID.nameUUIDFromBytes(SKIN_URL.getBytes(StandardCharsets.UTF_8)));
        PlayerTextures textures = profile.getTextures();
        textures.setSkin(URI.create(SKIN_URL).toURL());
        profile.setTextures(textures);
        return ResolvableProfile.resolvableProfile(profile);
    }
}
