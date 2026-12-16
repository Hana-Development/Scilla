package org.hanayori.scilla.profile;

import org.hanayori.aster.component.Service;
import org.hanayori.aster.database.Repository;
import org.hanayori.scilla.database.ScillaDatabase;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Service
public class ProfileRepository {

    private final ScillaDatabase database;
    private final Repository<UUID, Profile> profiles;

    public ProfileRepository(ScillaDatabase database) {
        this.database = database;
        this.profiles = database.repository("profiles", Profile.class);
    }

    public CompletableFuture<Optional<Profile>> find(UUID uniqueId) {
        return this.database.async(() -> this.profiles.find(uniqueId));
    }

    public CompletableFuture<Optional<Profile>> findByName(String name) {
        return this.database.async(() -> this.profiles.findBy("name", name).stream().findFirst());
    }

    public CompletableFuture<Void> save(Profile profile) {
        Profile impl = (Profile) profile;
        return this.database.async(() -> this.profiles.save(impl.getUniqueId(), impl));
    }

    public CompletableFuture<List<Profile>> findTop(StatType statType, int limit) {
        String path = "statsMap." + statType.name() + ".amount";
        return this.database.async(() -> this.profiles.findTop(path, limit));
    }

    public CompletableFuture<Boolean> delete(UUID uniqueId) {
        return this.database.async(() -> this.profiles.delete(uniqueId));
    }

    public CompletableFuture<Void> deleteAll() {
        return this.database.async(() -> {
            // shortcut: Aster Repository has no bulk deleteAll; upgrade if Aster adds one
            for (Profile profile : this.profiles.findAll()) {
                if (profile.getUniqueId() != null) {
                    this.profiles.delete(profile.getUniqueId());
                }
            }
        });
    }
}
