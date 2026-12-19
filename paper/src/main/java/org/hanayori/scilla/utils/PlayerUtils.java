package org.hanayori.scilla.utils;

import lombok.experimental.UtilityClass;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.hanayori.aster.schedule.Schedulers;
import org.hanayori.scilla.Scilla;

import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

@UtilityClass
public class PlayerUtils {

    public void healPlayer(Player player) {
        player.setHealth(getMaxHealth(player));
    }

    public void clear(Player player) {
        player.setHealth(getMaxHealth(player));
        player.setFoodLevel(20);
        player.setSaturation(20.0f);
        player.setExhaustion(0.0f);
        player.setFireTicks(0);
        player.setExp(0.0f);
        player.setLevel(0);
        player.setFallDistance(0.0f);
        player.getInventory().clear();
        player.getInventory().setArmorContents(null);
        player.getActivePotionEffects().forEach(effect -> player.removePotionEffect(effect.getType()));
        player.setGameMode(GameMode.SURVIVAL);
        player.setAllowFlight(false);
        player.setFlying(false);
    }

    /** Reads something from the player on their own thread. Gives the fallback if they are gone or reading fails. */
    public <T> CompletableFuture<T> read(Player player, Supplier<T> reader, T fallback) {
        CompletableFuture<T> future = new CompletableFuture<>();
        Schedulers.getEntityScheduler(player)
                .execute(() -> future.complete(reader.get()))
                .whenComplete((v, t) -> future.complete(fallback));
        return future;
    }

    /** {@link Player#teleport(Location)} on Paper; on Canvas it happens on the player's next tick. */
    public CompletableFuture<Boolean> teleport(Player player, Location location) {
        if (!Scilla.CANVAS) {
            return CompletableFuture.completedFuture(player.teleport(location));
        }
        Location target = location.clone();
        return Schedulers.getEntityScheduler(player)
                .schedule(() -> player.teleportAsync(target))
                .thenCompose(teleported -> teleported)
                .exceptionally(t -> false);
    }

    public double getMaxHealth(Player player) {
        return player.getAttribute(Attribute.MAX_HEALTH).getValue();
    }

    public void setMaxHealth(Player player, double health) {
        player.getAttribute(Attribute.MAX_HEALTH).setBaseValue(health);
    }

    public ItemStack getItemInHand(Player player) {
        return player.getInventory().getItemInMainHand();
    }

    public void setItemInHand(Player player, ItemStack item) {
        player.getInventory().setItemInMainHand(item);
    }

    public ItemStack getItemInOffHand(Player player) {
        return player.getInventory().getItemInOffHand();
    }

    public void setItemInOffHand(Player player, ItemStack item) {
        player.getInventory().setItemInOffHand(item);
    }

    public void playSound(Sound sound, Sound fallback) {
        Sound chosen = sound != null ? sound : fallback;
        Bukkit.getOnlinePlayers().forEach(player -> playSound(player, chosen));
    }

    public void playSound(Sound sound) {
        Bukkit.getOnlinePlayers().forEach(player -> playSound(player, sound));
    }

    public void playSound(Player player, Sound sound, Sound fallback) {
        playSound(player, sound != null ? sound : fallback);
    }

    public void playSound(Player player, Sound sound) {
        if (sound != null) {
            player.playSound(player.getLocation(), sound, 1.0f, 1.0f);
        }
    }

    public void playSound(Location location, Sound sound, Sound fallback) {
        playSound(location, sound != null ? sound : fallback);
    }

    public void playSound(Location location, Sound sound) {
        if (sound != null && location.getWorld() != null) {
            location.getWorld().playSound(location, sound, 1.0f, 1.0f);
        }
    }
}
