package org.hanayori.aster.database;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.ToNumberPolicy;
import org.hanayori.aster.config.Mapper;
import org.hanayori.aster.database.sql.DatabaseConfiguration;
import org.hanayori.scilla.profile.StatType;
import org.hanayori.scilla.profile.Profile;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScillaProfileRepositoryTest {

    @TempDir
    File tempDir;

    @Test
    void profileRoundTripFindByNameAndFindTop() {
        Mapper mapper = new Mapper(List.of());
        Gson gson = new GsonBuilder().setObjectToNumberStrategy(ToNumberPolicy.LONG_OR_DOUBLE).create();
        SqlService sql = new SqlService(
                DatabaseConfiguration.h2(new File(tempDir, "scilla-test"), false),
                tempDir,
                message -> {});
        SqlBackend backend = new SqlBackend(sql, mapper, gson);

        try {
            backend.prepare("profiles", Profile.class);
            Repository<UUID, Profile> repo = new Repository<>(backend, mapper, "profiles", Profile.class);

            Profile alice = new Profile(UUID.randomUUID(), "Alice");
            alice.getStats(StatType.KILLS).setAmount(12);
            alice.getStats(StatType.ELO).setAmount(1350);

            Profile bob = new Profile(UUID.randomUUID(), "Bob");
            bob.getStats(StatType.KILLS).setAmount(25);
            bob.getStats(StatType.ELO).setAmount(1100);

            repo.save(alice.getUniqueId(), alice);
            repo.save(bob.getUniqueId(), bob);

            Optional<Profile> loaded = repo.find(alice.getUniqueId());
            assertTrue(loaded.isPresent());
            assertEquals("Alice", loaded.get().getName());
            assertEquals(12, loaded.get().getStats(StatType.KILLS).getAmount());
            assertEquals(1350, loaded.get().getStats(StatType.ELO).getAmount());
            assertEquals(0, loaded.get().getStats(StatType.WINS).getAmount());

            List<Profile> byName = repo.findBy("name", "Bob");
            assertEquals(1, byName.size());
            assertEquals(bob.getUniqueId(), byName.getFirst().getUniqueId());

            List<Profile> topKills = repo.findTop("statsMap." + StatType.KILLS.name() + ".amount", 10);
            assertEquals(List.of(bob.getUniqueId(), alice.getUniqueId()),
                    topKills.stream().map(Profile::getUniqueId).toList());

            assertTrue(repo.delete(alice.getUniqueId()));
            assertTrue(repo.find(alice.getUniqueId()).isEmpty());
        } finally {
            backend.close();
        }
    }
}
