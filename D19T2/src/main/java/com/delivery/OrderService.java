package com.delivery;

import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class OrderService {
    private static final Logger log = LoggerFactory.getLogger(OrderService.class);
    private final Map<String, Order> orders = new ConcurrentHashMap<>();

    public OrderService(@Value("${delivery.seed.count:35000}") int count) {
        if (count < 0 || count > 1_000_000)
            throw new IllegalArgumentException("delivery.seed.count must be 0 to 1000000");
        long start = System.nanoTime();
        Status[] statuses = Status.values();
        for (int i = 1; i <= count; i++) {
            String id = String.format("ORD-%07d", i);
            orders.put(id, new Order(id, "Customer " + (i % 500),
                    BigDecimal.valueOf(100 + (i * 37) % 900), statuses[i % statuses.length]));
        }
        log.info("TIMING Seed {} orders : {} ms", count, (System.nanoTime() - start) / 1_000_000);
    }

    public Order get(String id) {
        Order order = orders.get(id);
        if (order == null) throw new OrderNotFoundException("No such order: " + id);
        return order;
    }

    public Order create(String id, String customer, BigDecimal amount) {
        Order order = new Order(id, customer.trim(), amount, Status.PLACED);
        if (orders.putIfAbsent(id, order) != null)
            throw new DuplicateOrderException("Order already exists: " + id);
        return order;
    }

    public Order move(String id, Status next) {
        Order updated = orders.computeIfPresent(id, (key, current) -> {
            if (!current.status().canMoveTo(next))
                throw new InvalidStatusChangeException("Cannot move " + key + " from " + current.status() + " to " + next);
            return current.withStatus(next);
        });
        if (updated == null) throw new OrderNotFoundException("No such order: " + id);
        return updated;
    }
}
