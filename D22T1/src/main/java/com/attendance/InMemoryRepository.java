package com.attendance;

import java.util.*;
import java.util.function.Function;

/** Works for any type; you tell it how to get an item's id. */
public class InMemoryRepository<K, V> implements Repository<K, V> {
    private final Map<K, V> items = new HashMap<>();
    private final Function<V, K> idOf;

    public InMemoryRepository(Function<V, K> idOf) {
        this.idOf = Objects.requireNonNull(idOf);
    }

    @Override
    public void add(V value) {
        K id = idOf.apply(Objects.requireNonNull(value, "value is required"));
        if (items.putIfAbsent(id, value) != null) {
            throw new IllegalStateException("Already exists: " + id);
        }
    }

    @Override
    public Optional<V> findById(K id) {
        return Optional.ofNullable(items.get(id));
    }

    @Override
    public boolean delete(K id) {
        return items.remove(id) != null;
    }

    @Override
    public Set<K> ids() {
        return Set.copyOf(items.keySet());
    }

    @Override
    public List<V> findAll(Comparator<? super V> order) {
        return items.values().stream().sorted(order).toList();
    }

    @Override
    public int size() {
        return items.size();
    }
}
