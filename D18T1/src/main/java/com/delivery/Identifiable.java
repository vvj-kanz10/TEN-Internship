package com.delivery;

/** Anything that can be stored in a repository needs an id. */
public interface Identifiable<K> {
    K id();
}
