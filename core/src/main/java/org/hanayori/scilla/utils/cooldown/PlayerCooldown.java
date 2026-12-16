package org.hanayori.scilla.utils.cooldown;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.text.DecimalFormat;
import java.util.UUID;
import java.util.function.Consumer;

public class PlayerCooldown extends Cooldown<UUID> {

    private final DecimalFormat secondFormat;

    public PlayerCooldown(long defaultCooldown) {
        this(defaultCooldown, null);
    }

    public PlayerCooldown(long defaultCooldown, Consumer<Player> removalListener) {
        super(
                defaultCooldown,
                removalListener == null
                        ? null
                        : uuid -> {
                            Player player = Bukkit.getPlayer(uuid);
                            if (player != null) {
                                removalListener.accept(player);
                            }
                        });
        this.secondFormat = new DecimalFormat("#0.0");
    }

    public void addCooldown(Player player) {
        super.addCooldown(player.getUniqueId());
    }

    public void addCooldown(Player player, long durationMillis) {
        super.addCooldown(player.getUniqueId(), durationMillis);
    }

    public void removeCooldown(Player player) {
        super.removeCooldown(player.getUniqueId());
    }

    public boolean isCooldown(Player player) {
        return super.isCooldown(player.getUniqueId());
    }

    public long getCooldown(Player player) {
        return super.getCooldown(player.getUniqueId());
    }

    public String getCooldownMillis(Player player) {
        return secondFormat.format((float) this.getCooldown(player) / 1000.0F);
    }
}
