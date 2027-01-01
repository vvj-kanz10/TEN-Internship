package com.attendance;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface Repository<K, V> {
    void add(V value);
    Optional<V> findById(K id);
    boolean delete(K id);
    Set<K> ids();
    List<V> findAll(Comparator<? super V> order);
    int size();
}
