package com.catalogue.repo;

/** Anything that can be stored in a repository has a unique id. */
public interface Identifiable<K> {
    K getId();
}
