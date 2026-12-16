package org.hanayori.scilla.metadata;

import java.util.Objects;

public record MetaKey<T>(String id, Class<T> type) {

    public static <T> MetaKey<T> create(String id, Class<T> type) {
        return new MetaKey<>(Objects.requireNonNull(id, "id"), Objects.requireNonNull(type, "type"));
    }

    public static MetaKey<String> createStringKey(String id) {
        return create(id, String.class);
    }

    public static MetaKey<Integer> createIntegerKey(String id) {
        return create(id, Integer.class);
    }

    public static MetaKey<Boolean> createBooleanKey(String id) {
        return create(id, Boolean.class);
    }
}
