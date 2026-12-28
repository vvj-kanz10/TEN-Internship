package com.delivery;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    public record NewOrder(@NotNull @DecimalMin("0.01") @Digits(integer = 6, fraction = 2) BigDecimal amount) { }

    public record StatusChange(@NotNull Status status) { }

    private static final Logger log = LoggerFactory.getLogger(OrderController.class);
    private final Map<String, Order> orders = new ConcurrentHashMap<>();
    private final Map<String, ConcurrentLinkedQueue<String>> byOwner = new ConcurrentHashMap<>();

    public OrderController(@Value("${delivery.seed.count:40000}") int count) {
        if (count < 0 || count > 1_000_000)
            throw new IllegalArgumentException("delivery.seed.count must be 0 to 1000000");
        long start = System.nanoTime();
        // "seed-" has a hyphen, which usernames cannot, so nobody can register as a seeded owner
        for (int i = 1; i <= count; i++)
            add(new Order(String.format("ORD-%07d", i), "seed-" + (i % 500),
                    BigDecimal.valueOf(100 + (i * 37) % 900), Status.PLACED));
        log.info("TIMING Seed {} orders : {} ms", count, (System.nanoTime() - start) / 1_000_000);
    }

    /** The owner comes from the token, never from the request body. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Order create(@Valid @RequestBody NewOrder body, Authentication user) {
        Order order = new Order(UUID.randomUUID().toString(), user.getName(), body.amount(), Status.PLACED);
        add(order);
        return order;
    }

    @GetMapping
    public List<Order> mine(Authentication user) {
        var ids = byOwner.getOrDefault(user.getName(), new ConcurrentLinkedQueue<>());
        return ids.stream().limit(100).map(orders::get).toList();
    }

    /** Someone else's order looks the same as a missing one. */
    @GetMapping("/{id}")
    public Order get(@PathVariable String id, Authentication user) {
        Order order = orders.get(id);
        boolean admin = user.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (order == null || (!admin && !order.owner().equals(user.getName())))
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "no such order");
        return order;
    }

    @PatchMapping("/{id}/status")
    public Order move(@PathVariable String id, @Valid @RequestBody StatusChange body) {
        Order updated = orders.computeIfPresent(id, (key, current) -> {
            if (!current.status().canMoveTo(body.status()))
                throw new ResponseStatusException(HttpStatus.CONFLICT, "status change not allowed");
            return current.withStatus(body.status());
        });
        if (updated == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "no such order");
        return updated;
    }

    private void add(Order order) {
        orders.put(order.id(), order);
        byOwner.computeIfAbsent(order.owner(), k -> new ConcurrentLinkedQueue<>()).add(order.id());
    }
}
