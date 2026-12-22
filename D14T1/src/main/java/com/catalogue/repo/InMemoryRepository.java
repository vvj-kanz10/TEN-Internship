package com.catalogue.repo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.NavigableMap;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;

/** Generic TreeMap-backed store: O(log n) add, find and remove, always iterates in id order. */
public class InMemoryRepository<K extends Comparable<? super K>, T extends Identifiable<K>> implements Repository<K, T> {
    private final NavigableMap<K, T> byId = new TreeMap<>();

    @Override
    public void add(T item) {
        Objects.requireNonNull(item, "item must not be null");
        if (byId.putIfAbsent(item.getId(), item) != null) {
            throw new IllegalStateException("Duplicate id: " + item.getId());
        }
    }

    @Override
    public Optional<T> findById(K id) {
        return id == null ? Optional.empty() : Optional.ofNullable(byId.get(id));
    }

    @Override
    public boolean remove(K id) {
        return id != null && byId.remove(id) != null;
    }

    @Override
    public List<T> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(byId.values()));
    }

    @Override
    public List<T> findAllSorted(Comparator<? super T> order) {
        List<T> copy = new ArrayList<>(byId.values());
        copy.sort(order);
        return Collections.unmodifiableList(copy);
    }

    @Override
    public int size() { return byId.size(); }
}
