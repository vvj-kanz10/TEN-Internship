package com.catalogue.repo;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/** A generic store that works for any item with an id. */
public interface Repository<K, T extends Identifiable<K>> {
    /** @throws IllegalStateException if the id already exists */
    void add(T item);
    Optional<T> findById(K id);
    boolean remove(K id);
    /** All items, in id order. */
    List<T> findAll();
    /** All items as a new list sorted by the given order. */
    List<T> findAllSorted(Comparator<? super T> order);
    int size();
}
