package com.hospital.repository;

import com.hospital.exception.DuplicateEntityException;
import com.hospital.exception.EntityNotFoundException;
import com.hospital.model.Identifiable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Thread-safe generic repository backed by Map (O(1) lookup),
 * Set (unique IDs), and sorted List views.
 */
public class InMemoryGenericRepository<T extends Identifiable<ID>, ID> implements Repository<T, ID> {
    private final Map<ID, T> store = new HashMap<>();
    private final Set<ID> uniqueIds = new LinkedHashSet<>();
    private final Comparator<T> defaultComparator;
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

    public InMemoryGenericRepository(Comparator<T> defaultComparator) {
        this.defaultComparator = Objects.requireNonNull(defaultComparator, "defaultComparator must not be null");
    }

    @Override
    public T save(T entity) {
        Objects.requireNonNull(entity, "entity must not be null");
        ID id = Objects.requireNonNull(entity.getId(), "entity id must not be null");
        lock.writeLock().lock();
        try {
            if (!uniqueIds.add(id)) {
                throw new DuplicateEntityException("Entity already exists with id: " + id);
            }
            store.put(id, entity);
            return entity;
        } finally {
            lock.writeLock().unlock();
        }
    }

    @Override
    public T update(T entity) {
        Objects.requireNonNull(entity, "entity must not be null");
        ID id = Objects.requireNonNull(entity.getId(), "entity id must not be null");
        lock.writeLock().lock();
        try {
            if (!store.containsKey(id)) {
                throw new EntityNotFoundException("Entity not found with id: " + id);
            }
            store.put(id, entity);
            return entity;
        } finally {
            lock.writeLock().unlock();
        }
    }

    @Override
    public Optional<T> findById(ID id) {
        if (id == null) {
            return Optional.empty();
        }
        lock.readLock().lock();
        try {
            return Optional.ofNullable(store.get(id));
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public boolean existsById(ID id) {
        if (id == null) {
            return false;
        }
        lock.readLock().lock();
        try {
            return uniqueIds.contains(id);
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public T deleteById(ID id) {
        if (id == null) {
            throw new IllegalArgumentException("id must not be null");
        }
        lock.writeLock().lock();
        try {
            T removed = store.remove(id);
            if (removed == null) {
                throw new EntityNotFoundException("Entity not found with id: " + id);
            }
            uniqueIds.remove(id);
            return removed;
        } finally {
            lock.writeLock().unlock();
        }
    }

    @Override
    public List<T> findAllSorted() {
        return findAllSorted(defaultComparator);
    }

    @Override
    public List<T> findAllSorted(Comparator<T> comparator) {
        Comparator<T> active = comparator == null ? defaultComparator : comparator;
        lock.readLock().lock();
        try {
            List<T> sorted = new ArrayList<>(store.values());
            sorted.sort(active);
            return Collections.unmodifiableList(sorted);
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public List<T> findBy(Predicate<T> filter, Comparator<T> comparator) {
        Objects.requireNonNull(filter, "filter must not be null");
        Comparator<T> active = comparator == null ? defaultComparator : comparator;
        lock.readLock().lock();
        try {
            return store.values().stream()
                    .filter(filter)
                    .sorted(active)
                    .collect(Collectors.toUnmodifiableList());
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public Set<ID> findAllIds() {
        lock.readLock().lock();
        try {
            return Collections.unmodifiableSet(new LinkedHashSet<>(uniqueIds));
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public long count() {
        lock.readLock().lock();
        try {
            return store.size();
        } finally {
            lock.readLock().unlock();
        }
    }
}
