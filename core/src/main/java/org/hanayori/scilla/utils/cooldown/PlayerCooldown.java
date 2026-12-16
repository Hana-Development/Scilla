package org.hanayori.scilla.utils.cooldown;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.UUID;
import java.util.function.Consumer;

public class PlayerCooldown extends Cooldown<UUID> {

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
}
