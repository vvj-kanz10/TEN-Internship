package com.delivery;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

public class Tracker {
    private final Map<String, Order> orders = new LinkedHashMap<>();
    private final double maxAmount;

    public Tracker(double maxAmount) {
        this.maxAmount = maxAmount;
    }

    public void add(Order order) {
        if (order.amount() > maxAmount) throw new IllegalArgumentException("Amount above limit: " + order.id());
        if (orders.putIfAbsent(order.id(), order) != null)
            throw new IllegalArgumentException("Duplicate order id: " + order.id());
    }

    public Order find(String id) {
        Order order = orders.get(id);
        if (order == null) throw new NoSuchElementException("No such order: " + id);
        return order;
    }

    public void move(String id, Status next) {
        Order o = find(id);
        if (!o.status().canMoveTo(next))
            throw new IllegalStateException("Cannot move " + id + " from " + o.status() + " to " + next);
        orders.put(id, new Order(o.id(), o.customer(), o.amount(), next));
    }

    public Map<Status, Long> countByStatus() {
        return orders.values().stream().collect(Collectors.groupingBy(Order::status, Collectors.counting()));
    }

    public int size() {
        return orders.size();
    }
}
