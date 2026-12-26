package com.delivery;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/** Business logic. Orders live in a thread-safe map because web requests run in parallel. */
@Service
public class OrderService {
    public record Page(List<Order> items, int page, int size, long total) { }

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);
    private final Map<String, Order> orders = new ConcurrentHashMap<>();

    public OrderService(@Value("${delivery.seed.count:30000}") int seedCount) {
        if (seedCount < 0 || seedCount > 1_000_000)
            throw new IllegalArgumentException("delivery.seed.count must be 0 to 1000000");
        long start = System.nanoTime();
        Status[] statuses = Status.values();
        for (int i = 1; i <= seedCount; i++) {
            String id = String.format("ORD-%07d", i);
            orders.put(id, new Order(id, "Customer " + (i % 500),
                    BigDecimal.valueOf(100 + (i * 37) % 900), statuses[i % statuses.length]));
        }
        log.info("Seeded {} orders in {} ms", seedCount, (System.nanoTime() - start) / 1_000_000);
    }

    public Page search(Status status, String customer, BigDecimal min, BigDecimal max,
                       String sort, String direction, int page, int size) {
        if (min != null && max != null && min.compareTo(max) > 0)
            throw new IllegalArgumentException("minAmount cannot be more than maxAmount");

        Comparator<Order> order = Comparator.comparing(Order::id);
        if (sort.equals("amount")) order = Comparator.comparing(Order::amount).thenComparing(Order::id);
        if (direction.equals("desc")) order = order.reversed();

        List<Order> matches = filtered(status, customer, min, max).sorted(order).toList();
        // long maths so a huge page number cannot overflow
        int from = (int) Math.min((long) page * size, matches.size());
        int to = Math.min(from + size, matches.size());
        return new Page(matches.subList(from, to), page, size, matches.size());
    }

    private Stream<Order> filtered(Status status, String customer, BigDecimal min, BigDecimal max) {
        return orders.values().stream()
                .filter(o -> status == null || o.status() == status)
                .filter(o -> customer == null || o.customer().equalsIgnoreCase(customer.trim()))
                .filter(o -> min == null || o.amount().compareTo(min) >= 0)
                .filter(o -> max == null || o.amount().compareTo(max) <= 0);
    }

    public Order get(String id) {
        Order order = orders.get(id);
        if (order == null) throw new NoSuchElementException("No such order: " + id);
        return order;
    }

    public Order create(String id, String customer, BigDecimal amount) {
        Order order = new Order(id, customer.trim(), amount, Status.PLACED);
        if (orders.putIfAbsent(id, order) != null)
            throw new IllegalStateException("Order already exists: " + id);
        return order;
    }

    /** compute() makes check-and-change one step, so two requests cannot both move an order. */
    public Order move(String id, Status next) {
        Order updated = orders.computeIfPresent(id, (key, current) -> {
            if (!current.status().canMoveTo(next))
                throw new IllegalStateException("Cannot move " + key + " from " + current.status() + " to " + next);
            return current.withStatus(next);
        });
        if (updated == null) throw new NoSuchElementException("No such order: " + id);
        return updated;
    }
}
