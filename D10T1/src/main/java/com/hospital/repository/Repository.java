package com.hospital.repository;

import com.hospital.model.Identifiable;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;

public interface Repository<T extends Identifiable<ID>, ID> {
    T save(T entity);
    T update(T entity);
    Optional<T> findById(ID id);
    boolean existsById(ID id);
    T deleteById(ID id);
    List<T> findAllSorted();
    List<T> findAllSorted(Comparator<T> comparator);
    List<T> findBy(Predicate<T> filter, Comparator<T> comparator);
    Set<ID> findAllIds();
    long count();
}
