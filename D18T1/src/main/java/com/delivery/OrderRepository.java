package com.delivery;

import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Orders, with extra indexes: status, customer (Map of Sets) and amount (SortedList). */
public class OrderRepository extends Repository<String, Order> {
    private final double maxAmount;
    private final Map<Status, Set<String>> byStatus = new EnumMap<>(Status.class);
    private final Map<String, Set<String>> byCustomer = new HashMap<>();
    private final SortedList<Order> byAmount = new SortedList<>(
            Comparator.comparingDouble(Order::amount).thenComparing(Order::id));

    public OrderRepository(double maxAmount) {
        this.maxAmount = maxAmount;
    }

    @Override
    public void add(Order order) {
        checkLimit(order);
        super.add(order);
    }

    @Override
    public void addAll(List<? extends Order> orders) {
        orders.forEach(this::checkLimit);
        super.addAll(orders);
    }

    @Override
    public void update(Order order) {
        checkLimit(order);
        super.update(order);
    }

    public void move(String id, Status next) {
        Order order = get(id);
        if (next == null || !order.status().canMoveTo(next))
            throw new IllegalStateException("Cannot move " + id + " from " + order.status() + " to " + next);
        update(order.withStatus(next));
    }

    public List<Order> withStatus(Status status) {
        return byStatus.getOrDefault(status, Set.of()).stream().map(this::get).toList();
    }

    public List<Order> ofCustomer(String customer) {
        return byCustomer.getOrDefault(customer, Set.of()).stream().map(this::get).toList();
    }

    public Set<String> customers() {
        return Set.copyOf(byCustomer.keySet());
    }

    /** Largest amounts first. */
    public List<Order> top(int n) {
        if (n < 0) throw new IllegalArgumentException("n cannot be negative");
        return byAmount.asList().reversed().stream().limit(n).toList();
    }

    private void checkLimit(Order order) {
        if (order.amount() > maxAmount) throw new IllegalArgumentException("Amount above limit: " + order.id());
    }

    @Override
    protected void added(Order order) {
        index(order);
        byAmount.add(order);
    }

    @Override
    protected void addedAll(List<? extends Order> orders) {
        orders.forEach(this::index);
        byAmount.addAll(orders);
    }

    @Override
    protected void removed(Order order) {
        drop(byStatus, order.status(), order.id());
        drop(byCustomer, order.customer(), order.id());
        byAmount.remove(order);
    }

    private void index(Order order) {
        byStatus.computeIfAbsent(order.status(), k -> new LinkedHashSet<>()).add(order.id());
        byCustomer.computeIfAbsent(order.customer(), k -> new LinkedHashSet<>()).add(order.id());
    }

    private static <K> void drop(Map<K, Set<String>> index, K key, String id) {
        Set<String> ids = index.get(key);
        ids.remove(id);
        if (ids.isEmpty()) index.remove(key);
    }
}
