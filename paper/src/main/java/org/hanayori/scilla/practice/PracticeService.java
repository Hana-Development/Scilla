package org.hanayori.scilla.practice;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.hanayori.aster.component.PostInit;
import org.hanayori.aster.component.Service;
import org.hanayori.aster.schedule.Schedulers;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.game.GameState;
import org.hanayori.scilla.config.impl.PracticeConfig;
import org.hanayori.scilla.kit.Kit;
import org.hanayori.scilla.ui.hotbar.HotBar;
import org.hanayori.scilla.utils.LocationEx;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.PlayerUtils;
import org.hanayori.scilla.utils.Utilities;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CompletableFuture;

@Getter
@Setter
@Service
@RequiredArgsConstructor
public class PracticeService {

    private final GameService gameService;
    private final PracticeConfig practiceConfig;
    private final HotBar hotBar;
    private final Set<UUID> players = ConcurrentHashMap.newKeySet();
    private Kit kit;
    private int maxPlayers;
    private int teleportRadius;
    private volatile boolean opened;

    @PostInit
    public void onPostInit() {
        this.kit = practiceConfig.getKit();
        this.maxPlayers = practiceConfig.getMaxPlayers();
        this.teleportRadius = practiceConfig.getTeleportRadius();
        this.opened = false;

        if (practiceConfig.isAutoEnable()) {
            setOpened(true, Bukkit.getConsoleSender());
        }
    }

    public void join(Player player) {
        if (!this.opened) {
            player.sendRichMessage(Message.PRACTICE_IS_DISABLED);
            return;
        }

        if (this.players.size() >= this.maxPlayers) {
            player.sendRichMessage(Message.PRACTICE_FULL);
            return;
        }

        player.getInventory().clear();
        player.getInventory().setArmorContents(null);

        this.players.add(player.getUniqueId());

        Schedulers.getEntityScheduler(player)
                .runLater(
                        () -> {
                            player.getInventory().setArmorContents(kit.getArmors());
                            player.getInventory().setContents(kit.getItems());
                            player.setFallDistance(0);
                            getRandomLocation()
                                    .thenAccept(location -> Schedulers.getEntityScheduler(player)
                                            .execute(() -> player.teleportAsync(location)));
                            PlayerUtils.playSound(player, Sound.BLOCK_NOTE_BLOCK_BASS);
                        },
                        5L);
    }

    public void leave(Player player) {
        this.players.remove(player.getUniqueId());

        Schedulers.getEntityScheduler(player)
                .runLater(
                        () -> {
                            hotBar.apply(player);
                            LocationEx.LOBBY.teleport(player);
                            PlayerUtils.playSound(player, Sound.BLOCK_NOTE_BLOCK_BASS);
                        },
                        5L);
    }

    public void broadcast(String message) {
        this.players.forEach(uuid -> {
            Player player = Bukkit.getPlayer(uuid);
            if (player != null) {
                player.sendRichMessage(message);
            }
        });
    }

    public void broadcastDeathMessage(PlayerDeathEvent event) {
        Component deathMessage = event.deathMessage();
        if (deathMessage == null) {
            return;
        }
        for (UUID uuid : this.players) {
            Player recipient = Bukkit.getPlayer(uuid);
            if (recipient != null) {
                recipient.sendMessage(deathMessage);
            }
        }
    }

    public void setOpened(boolean opened, CommandSender sender) {
        boolean currentlyOpened = this.opened;

        if (opened) {
            if (gameService.getRegistry().getState() != GameState.LOBBY) {
                if (!currentlyOpened) {
                    this.opened = false;
                }

                if (sender != null) {
                    sender.sendRichMessage(Message.PRACTICE_LOBBY_ONLY);
                }
                return;
            }

            if (currentlyOpened) {
                return;
            }

            this.opened = true;

            Utilities.broadcast(Message.PRACTICE_ENABLED.replace(
                    "<player>", sender instanceof Player ? sender.getName() : "Console"));
            return;
        }

        if (!currentlyOpened) {
            return;
        }

        this.opened = false;

        for (UUID uuid : this.players) {
            Player player = Bukkit.getPlayer(uuid);
            if (player != null) {
                LocationEx.LOBBY.teleport(player);
                Schedulers.getEntityScheduler(player).execute(() -> hotBar.apply(player));
            }
        }

        this.players.clear();
        Utilities.broadcast(
                Message.PRACTICE_DISABLED.replace("<player>", sender instanceof Player ? sender.getName() : "Console"));
    }

    public CompletableFuture<Location> getRandomLocation() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        Location location = LocationEx.PRACTICE.getLocation();
        int x = location.getBlockX() + random.nextInt(this.teleportRadius * 2 + 1) - this.teleportRadius;
        int z = location.getBlockZ() + random.nextInt(this.teleportRadius * 2 + 1) - this.teleportRadius;

        World world = location.getWorld();
        if (world == null) {
            throw new IllegalStateException("Practice world is null");
        }

        return Utilities.highestBlockY(world, x, z).thenApply(y -> new Location(world, x + 0.5, y + 1, z + 0.5));
    }

    public boolean isInPractice(Player player) {
        return this.players.contains(player.getUniqueId());
    }
}
