package org.hanayori.scilla.profile;

import com.destroystokyo.paper.profile.PlayerProfile;
import io.papermc.paper.connection.PlayerConfigurationConnection;
import io.papermc.paper.connection.PlayerLoginConnection;
import io.papermc.paper.event.connection.PlayerConnectionValidateLoginEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.hanayori.aster.component.PreDestroy;
import org.hanayori.aster.component.Service;
import org.hanayori.aster.util.text.TextUtil;
import org.hanayori.scilla.utils.UHCUtils;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProfileService implements Listener {

    private final ProfileRepository repository;
    private final Map<UUID, Profile> profiles = new ConcurrentHashMap<>();
    private final Map<UUID, CompletableFuture<Void>> pendingSaves = new ConcurrentHashMap<>();

    public Profile getProfile(UUID uniqueId) {
        Profile cached = this.profiles.get(uniqueId);
        if (cached != null) {
            return cached;
        }
        return this.repository.find(uniqueId).join().orElse(null);
    }

    public CompletableFuture<Optional<Profile>> findByName(String name) {
        Player online = Bukkit.getPlayerExact(name);
        if (online != null) {
            Profile cached = this.profiles.get(online.getUniqueId());
            if (cached != null) {
                return CompletableFuture.completedFuture(Optional.of(cached));
            }
        }
        return this.repository.findByName(name).thenApply(opt -> opt.map(p -> p));
    }

    public CompletableFuture<Profile> loadOrCreateProfile(UUID uniqueId, String name) {
        // Wait for any in-flight quit save for this UUID so a fast relog cannot read stale data
        CompletableFuture<Void> previousSave =
                this.pendingSaves.getOrDefault(uniqueId, CompletableFuture.completedFuture(null));

        return previousSave.exceptionally(ex -> null).thenCompose(v -> this.repository.find(uniqueId))
                .thenCompose(optional -> {
                    Profile profile = optional.orElseGet(() -> new Profile(uniqueId, name));
                    boolean changed = optional.isEmpty() || !Objects.equals(profile.getName(), name);
                    if (changed) {
                        profile.setName(name);
                    }
                    CompletableFuture<Void> saved =
                            changed ? this.repository.save(profile) : CompletableFuture.completedFuture(null);
                    return saved.thenApply(ignored -> {
                        this.profiles.put(uniqueId, profile);
                        return profile;
                    });
                });
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onAsyncPlayerPreLogin(AsyncPlayerPreLoginEvent event) {
        if (event.getLoginResult() != AsyncPlayerPreLoginEvent.Result.ALLOWED) {
            return;
        }

        UUID uuid = event.getUniqueId();
        String currentName = event.getName();

        try {
            // Login is already off the main thread and must wait for the profile before allowing join
            this.loadOrCreateProfile(uuid, currentName).join();
        } catch (Exception ex) {
            log.error("Failed to load profile for {} ({})", currentName, uuid, ex);
            event.disallow(
                    AsyncPlayerPreLoginEvent.Result.KICK_OTHER,
                    TextUtil.colorize("<red>Failed to load your data. Please reconnect!"));
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onAsyncPlayerPreLoginMonitor(AsyncPlayerPreLoginEvent event) {
        if (event.getLoginResult() != AsyncPlayerPreLoginEvent.Result.ALLOWED) {
            this.profiles.remove(event.getUniqueId());
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerConnectionValidateLoginMonitor(PlayerConnectionValidateLoginEvent event) {
        if (event.isAllowed()) {
            return;
        }
        UUID uuid = switch (event.getConnection()) {
            case PlayerLoginConnection login -> {
                PlayerProfile profile = login.getAuthenticatedProfile() != null
                        ? login.getAuthenticatedProfile()
                        : login.getUnsafeProfile();
                yield profile != null ? profile.getId() : null;
            }
            case PlayerConfigurationConnection config -> config.getProfile().getId();
            default -> null;
        };

        if (uuid != null) {
            this.profiles.remove(uuid);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        if (!this.profiles.containsKey(player.getUniqueId())) {
            player.kick(
                    TextUtil.colorize("<red>Failed to load your data. Please reconnect!"),
                    PlayerKickEvent.Cause.PLUGIN);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerQuit(PlayerQuitEvent event) {
        UUID uuid = event.getPlayer().getUniqueId();
        Profile profile = this.profiles.get(uuid);
        if (profile == null) {
            return;
        }

        if (!UHCUtils.isAlive(uuid)) {
            this.profiles.remove(uuid);
        }

        CompletableFuture<Void> saveFuture = this.save(profile);
        this.pendingSaves.put(uuid, saveFuture);
        saveFuture.whenComplete((v, ex) -> this.pendingSaves.remove(uuid, saveFuture));
    }

    public CompletableFuture<Void> save(Profile profile) {
        if (profile == null) {
            return CompletableFuture.completedFuture(null);
        }
        return this.repository.save(profile).whenComplete((v, ex) -> {
            if (ex != null) {
                log.error("Failed to save profile for {} ({})", profile.getName(), profile.getUniqueId(), ex);
            }
        });
    }

    public boolean hasCachedProfiles() {
        return !this.profiles.isEmpty();
    }

    public CompletableFuture<Void> saveAll() {
        if (this.profiles.isEmpty()) {
            return CompletableFuture.completedFuture(null);
        }
        return CompletableFuture.allOf(
                this.profiles.values().stream().map(this::save).toArray(CompletableFuture[]::new));
    }

    public CompletableFuture<Boolean> reset(Profile profile) {
        UUID uuid = profile.getUniqueId();
        CompletableFuture<Boolean> future;
        if (Bukkit.getPlayer(uuid) != null) {
            Profile fresh = new Profile(uuid, profile.getName());
            this.profiles.put(uuid, fresh);
            future = this.repository.save(fresh).thenApply(v -> true);
        } else {
            this.profiles.remove(uuid);
            future = this.repository.delete(uuid);
        }
        return future.whenComplete((v, ex) -> {
            if (ex != null) {
                log.error("Failed to reset profile for {} ({})", profile.getName(), uuid, ex);
            }
        });
    }

    public CompletableFuture<Void> wipeAll() {
        return this.repository.deleteAll()
                .thenRun(() -> this.profiles.replaceAll((uuid, existing) -> new Profile(uuid, existing.getName())))
                .whenComplete((v, ex) -> {
                    if (ex != null) {
                        log.error("Failed to wipe all profiles.", ex);
                    }
                });
    }

    public void evict(UUID uniqueId) {
        if (Bukkit.getPlayer(uniqueId) == null) {
            this.profiles.remove(uniqueId);
        }
    }

    @PreDestroy
    public void onPreDestroy() {
        // Saves run async, but shutdown must wait for them or data is lost
        CompletableFuture.allOf(
                        this.saveAll(),
                        CompletableFuture.allOf(this.pendingSaves.values().toArray(CompletableFuture[]::new)))
                .exceptionally(ex -> null)
                .join();
        this.profiles.clear();
        this.pendingSaves.clear();
    }
}
