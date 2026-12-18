package org.hanayori.scilla.leaderboard;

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
import org.hanayori.scilla.config.impl.LeaderboardConfig;
import org.hanayori.scilla.profile.StatType;
import org.hanayori.scilla.profile.Profile;
import org.hanayori.scilla.profile.ProfileService;
import org.hanayori.scilla.profile.ProfileRepository;
import org.hanayori.scilla.utils.Utilities;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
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
    private final LeaderboardConfig leaderboardConfig;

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

        Map<StatType, Position> savedLocations = this.leaderboardConfig.getLocations();
        if (savedLocations != null) {
            savedLocations.forEach((statType, position) -> {
                if (statType == null || position == null) {
                    return;
                }
                Leaderboard leaderboard = this.leaderboardMap.get(statType);
                if (leaderboard != null) {
                    this.holograms.putIfAbsent(
                            statType, new LeaderboardHologram(leaderboard, position, this.leaderboardConfig));
                }
            });
        }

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
            LeaderboardHologram created = new LeaderboardHologram(leaderboard, position, this.leaderboardConfig);
            this.holograms.put(statType, created);
            created.spawn();
        }

        Map<StatType, Position> locations = this.leaderboardConfig.getLocations();
        if (locations == null) {
            locations = new LinkedHashMap<>();
            this.leaderboardConfig.setLocations(locations);
        }
        locations.put(statType, position);
        this.leaderboardConfig.save();
    }

    public void deleteHologram(Leaderboard leaderboard) {
        StatType statType = leaderboard.getStatType();
        LeaderboardHologram removed = this.holograms.remove(statType);
        if (removed != null) {
            removed.remove();
        }
        Map<StatType, Position> locations = this.leaderboardConfig.getLocations();
        if (locations != null && locations.remove(statType) != null) {
            this.leaderboardConfig.save();
        }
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
