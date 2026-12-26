package com.delivery;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * A list that is always in order. The comparator must be a total order
 * (break ties by id), so that remove() finds exactly the right element.
 */
public class SortedList<E> {
    private final List<E> items = new ArrayList<>();
    private final Comparator<? super E> order;

    public SortedList(Comparator<? super E> order) {
        this.order = order;
    }

    public void add(E item) {
        int at = Collections.binarySearch(items, item, order);
        items.add(at >= 0 ? at : -at - 1, item);
    }

    /** Faster than adding one by one: append everything, then sort once. */
    public void addAll(Collection<? extends E> more) {
        items.addAll(more);
        items.sort(order);
    }

    public boolean remove(E item) {
        int at = Collections.binarySearch(items, item, order);
        if (at < 0) return false;
        items.remove(at);
        return true;
    }

    public List<E> asList() {
        return Collections.unmodifiableList(items);
    }

    public int size() {
        return items.size();
    }
}
