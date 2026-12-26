package com.delivery;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;

/** Generic repository: a Map for lookup by id and a SortedList for id order. */
public class Repository<K extends Comparable<? super K>, T extends Identifiable<K>> {
    private final Map<K, T> byId = new HashMap<>();
    private final SortedList<T> inIdOrder = new SortedList<>((a, b) -> a.id().compareTo(b.id()));

    public void add(T item) {
        Objects.requireNonNull(item, "item");
        if (byId.putIfAbsent(item.id(), item) != null)
            throw new IllegalArgumentException("Duplicate id: " + item.id());
        inIdOrder.add(item);
        added(item);
    }

    /** All or nothing: if any id is a duplicate, nothing is stored. */
    public void addAll(List<? extends T> items) {
        Set<K> incoming = new HashSet<>();
        for (T item : items) {
            Objects.requireNonNull(item, "item");
            if (byId.containsKey(item.id()) || !incoming.add(item.id()))
                throw new IllegalArgumentException("Duplicate id: " + item.id());
        }
        items.forEach(item -> byId.put(item.id(), item));
        inIdOrder.addAll(items);
        addedAll(items);
    }

    public T get(K id) {
        T item = byId.get(id);
        if (item == null) throw new NoSuchElementException("No such id: " + id);
        return item;
    }

    public void update(T item) {
        T old = get(item.id());
        inIdOrder.remove(old);
        removed(old);
        byId.put(item.id(), item);
        inIdOrder.add(item);
        added(item);
    }

    public void delete(K id) {
        T old = get(id);
        byId.remove(id);
        inIdOrder.remove(old);
        removed(old);
    }

    public List<T> findAll() {
        return inIdOrder.asList();
    }

    public int size() {
        return byId.size();
    }

    // Subclasses override these to keep their extra indexes up to date.
    protected void added(T item) { }

    protected void addedAll(List<? extends T> items) {
        items.forEach(this::added);
    }

    protected void removed(T item) { }
}
