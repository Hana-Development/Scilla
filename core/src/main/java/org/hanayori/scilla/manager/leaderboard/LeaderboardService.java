package org.hanayori.scilla.manager.leaderboard;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.hanayori.aster.component.PostInit;
import org.hanayori.aster.component.PreDestroy;
import org.hanayori.aster.component.Service;
import org.hanayori.aster.schedule.Schedulers;
import org.hanayori.aster.util.position.Position;
import org.hanayori.scilla.profile.StatType;
import org.hanayori.scilla.profile.Profile;
import org.hanayori.scilla.profile.ProfileService;
import org.hanayori.scilla.profile.ProfileRepository;
import org.hanayori.scilla.utils.Utilities;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
@Slf4j
public class LeaderboardService {

    private static final long REFRESH_TICKS = 10 * 60 * 20;

    private final ProfileService profileService;
    private final ProfileRepository profileRepository;
    private final HologramRepository hologramRepository;

    @Getter
    private final Map<StatType, Leaderboard> leaderboardMap = new EnumMap<>(StatType.class);

    private final Map<StatType, LeaderboardHologram> holograms = new ConcurrentHashMap<>();
    private ScheduledTask task;
    private boolean initialized;

    @PostInit
    public void onPostInit() {
        for (StatType statType : StatType.values()) {
            this.leaderboardMap.put(
                    statType,
                    new Leaderboard(statType, Utilities.getFormattedName(statType.name()), statType.getData()));
        }

        this.hologramRepository.findAll().thenAccept(entries -> {
            for (HologramRepository.HologramData data : entries) {
                if (data.getStatType() == null || data.getPosition() == null) {
                    continue;
                }
                Leaderboard leaderboard = this.leaderboardMap.get(data.getStatType());
                if (leaderboard != null) {
                    this.holograms.putIfAbsent(
                            data.getStatType(), new LeaderboardHologram(leaderboard, data.getPosition()));
                }
            }
        }).exceptionally(ex -> {
            log.error("Failed to load leaderboard holograms.", ex);
            return null;
        });

        this.task = Schedulers.getGlobalScheduler().runTimer(this::refresh, 100L, REFRESH_TICKS);
    }

    @PreDestroy
    public void onPreDestroy() {
        if (this.task != null) {
            this.task.cancel();
        }
        this.holograms.values().forEach(LeaderboardHologram::remove);
        this.holograms.clear();
    }

    public void createOrMoveHologram(Leaderboard leaderboard, Location location) {
        StatType statType = leaderboard.getStatType();
        Position position = Position.of(location);

        LeaderboardHologram existing = this.holograms.get(statType);
        if (existing != null && existing.getHologram() != null) {
            existing.move(location);
        } else {
            LeaderboardHologram created = new LeaderboardHologram(leaderboard, position);
            this.holograms.put(statType, created);
            created.spawn();
        }

        this.hologramRepository.save(statType, position).exceptionally(ex -> {
            log.error("Failed to save hologram for {}", statType, ex);
            return null;
        });
    }

    public void deleteHologram(Leaderboard leaderboard) {
        StatType statType = leaderboard.getStatType();
        LeaderboardHologram removed = this.holograms.remove(statType);
        if (removed != null) {
            removed.remove();
        }
        this.hologramRepository.delete(statType).exceptionally(ex -> {
            log.error("Failed to delete hologram for {}", statType, ex);
            return null;
        });
    }

    private void refresh() {
        if (this.initialized && Bukkit.getOnlinePlayers().isEmpty() && !this.profileService.hasCachedProfiles()) {
            return;
        }
        this.initialized = true;

        long startTime = System.currentTimeMillis();
        // Failed saves are logged by saveAll; refresh the leaderboard regardless
        this.profileService.saveAll().exceptionally(ex -> null)
                .thenCompose(v -> this.updateLeaderboards())
                .thenRun(() -> {
                    log.info("[Scilla] Leaderboards updated! Took {}ms.", System.currentTimeMillis() - startTime);
                    if (!this.holograms.isEmpty()) {
                        Schedulers.getGlobalScheduler().run(() -> this.holograms.values().forEach(LeaderboardHologram::spawn));
                    }
                })
                .exceptionally(ex -> {
                    log.error("Failed to refresh leaderboards.", ex);
                    return null;
                });
    }

    private CompletableFuture<Void> updateLeaderboards() {
        Map<StatType, CompletableFuture<List<Profile>>> queries = new EnumMap<>(StatType.class);
        for (StatType statType : StatType.values()) {
            queries.put(statType, this.profileRepository.findTop(statType, 10));
        }

        return CompletableFuture.allOf(queries.values().toArray(CompletableFuture[]::new)).thenRun(() -> {
            queries.forEach((statType, future) -> {
                Leaderboard leaderboard = this.leaderboardMap.get(statType);
                if (leaderboard == null) {
                    return;
                }
                Map<Integer, LeaderboardPlayer> updated = new HashMap<>();
                List<Profile> top = future.join();
                for (int i = 0; i < top.size(); i++) {
                    Profile profile = top.get(i);
                    updated.put(
                            i + 1,
                            new LeaderboardPlayer(
                                    i + 1,
                                    profile.getName(),
                                    String.valueOf(profile.getStats(statType).getAmount())));
                }
                leaderboard.getPlayers().clear();
                leaderboard.getPlayers().putAll(updated);
            });
        });
    }
}
