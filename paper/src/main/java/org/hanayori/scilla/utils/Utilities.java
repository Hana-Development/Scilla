package org.hanayori.scilla.utils;

import lombok.experimental.UtilityClass;
import org.bukkit.Bukkit;
import org.bukkit.GameRule;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.Tag;
import org.bukkit.World;
import org.bukkit.inventory.ItemStack;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.aster.schedule.Schedulers;
import org.hanayori.scilla.Scilla;

import java.net.MalformedURLException;
import java.net.URI;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadLocalRandom;

@UtilityClass
public class Utilities {

    public void broadcast(String message) {
        Bukkit.getServer().sendRichMessage(message);
    }

    public String getFormattedName(String string) {
        String[] words = string.split("_");
        StringBuilder formattedName = new StringBuilder();

        for (String word : words) {
            if (!word.isEmpty()) {
                formattedName
                        .append(Character.toUpperCase(word.charAt(0)))
                        .append(word.substring(1).toLowerCase())
                        .append(" ");
            }
        }

        return formattedName.toString().trim();
    }

    public void stop(long delayTicks) {
        Schedulers.getGlobalScheduler()
                .runLater(() -> Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "stop"), delayTicks);
    }

    // GameRule constants moved to GameRules in 26.x; registry keys work on 1.21.11 and 26.x.
    @SuppressWarnings("unchecked")
    public void setGameRule(World world, String key, boolean value) {
        world.setGameRule((GameRule<Boolean>) Registry.GAME_RULE.getOrThrow(NamespacedKey.minecraft(key)), value);
    }

    /** Loads the chunk and completes on the thread that owns it. */
    public CompletableFuture<Integer> highestBlockY(World world, int x, int z) {
        CompletableFuture<Integer> future = new CompletableFuture<>();
        world.getChunkAtAsync(x >> 4, z >> 4)
                .thenCompose(chunk -> Schedulers.getChunkScheduler(world, x >> 4, z >> 4)
                        .execute(() -> future.complete(world.getHighestBlockYAt(x, z))))
                .exceptionally(t -> {
                    future.completeExceptionally(t);
                    return null;
                });
        return future;
    }

    public void disable() {
        Schedulers.getGlobalScheduler()
                .run(() -> Scilla.getInstance().close());
    }

    public int getFortuneDrop(Material material, int fortuneLevel) {
        Random random = ThreadLocalRandom.current();

        if (Tag.REDSTONE_ORES.isTagged(material)) {
            int base = 4 + random.nextInt(2);
            if (fortuneLevel > 0) {
                base += random.nextInt(fortuneLevel + 2);
            }
            return base;
        }

        if (Tag.LAPIS_ORES.isTagged(material)) {
            int base = 4 + random.nextInt(5);
            if (fortuneLevel > 0) {
                base += random.nextInt(fortuneLevel + 2);
            }
            return base;
        }

        if (fortuneLevel <= 0) {
            return 1;
        }

        int extra = Math.max(0, random.nextInt(fortuneLevel + 2) - 1);
        return 1 + extra;
    }

    public ItemStack createSkull(String texture) {
        if (texture == null || texture.isBlank()) {
            return new ItemStack(Material.PLAYER_HEAD);
        }
        String url = texture.contains("://") ? texture : "https://textures.minecraft.net/texture/" + texture;
        try {
            return ItemBuilder.ofSkull(URI.create(url).toURL()).build();
        } catch (MalformedURLException | IllegalArgumentException e) {
            return new ItemStack(Material.PLAYER_HEAD);
        }
    }
}
