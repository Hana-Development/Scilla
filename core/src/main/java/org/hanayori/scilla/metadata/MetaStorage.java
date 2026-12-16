package org.hanayori.scilla.metadata;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

public class MetaStorage {

    private final Map<MetaKey<?>, Object> values = new ConcurrentHashMap<>();

    public static MetaStorage create() {
        return new MetaStorage();
    }

    public <T> void put(MetaKey<T> key, T value) {
        if (value == null) {
            values.remove(key);
        } else {
            values.put(key, value);
        }
    }

    public <T> void putIfAbsent(MetaKey<T> key, T value) {
        if (value != null) {
            values.putIfAbsent(key, value);
        }
    }

    public <T> Optional<T> get(MetaKey<T> key) {
        return Optional.ofNullable(getOrNull(key));
    }

    public <T> T getOrNull(MetaKey<T> key) {
        Object value = values.get(key);
        return value == null ? null : key.type().cast(value);
    }

    public <T> T getOrDefault(MetaKey<T> key, T defaultValue) {
        T value = getOrNull(key);
        return value != null ? value : defaultValue;
    }

    public <T> T getOrThrow(MetaKey<T> key) {
        T value = getOrNull(key);
        if (value == null) {
            throw new NoSuchElementException("No metadata value for key: " + key.id());
        }
        return value;
    }

    public <T> T getOrPut(MetaKey<T> key, Supplier<T> supplier) {
        Object value = values.computeIfAbsent(key, k -> supplier.get());
        return value == null ? null : key.type().cast(value);
    }

    public boolean has(MetaKey<?> key) {
        return values.containsKey(key);
    }

    public <T> T remove(MetaKey<T> key) {
        Object removed = values.remove(key);
        return removed == null ? null : key.type().cast(removed);
    }

    public void clear() {
        values.clear();
    }

    public boolean isEmpty() {
        return values.isEmpty();
    }
}
