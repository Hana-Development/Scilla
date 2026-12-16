package org.hanayori.scilla.manager.leaderboard;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hanayori.aster.component.Service;
import org.hanayori.aster.database.Repository;
import org.hanayori.aster.util.position.Position;
import org.hanayori.scilla.profile.StatType;
import org.hanayori.scilla.database.ScillaDatabase;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
public class HologramRepository {

    private final ScillaDatabase database;
    private final Repository<StatType, HologramData> holograms;

    public HologramRepository(ScillaDatabase database) {
        this.database = database;
        this.holograms = database.repository("holograms", HologramData.class);
    }

    public CompletableFuture<List<HologramData>> findAll() {
        return this.database.async(this.holograms::findAll);
    }

    public CompletableFuture<Void> save(StatType statType, Position position) {
        return this.database.async(() -> this.holograms.save(statType, new HologramData(statType, position)));
    }

    public CompletableFuture<Boolean> delete(StatType statType) {
        return this.database.async(() -> this.holograms.delete(statType));
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class HologramData {

        private StatType statType;
        private Position position;
    }
}
