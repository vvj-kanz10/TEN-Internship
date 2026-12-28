package com.delivery;

import java.math.BigDecimal;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Business rules. It only talks to the repository interface, so tests can mock the database. */
@Service
public class OrderService {
    private static final BigDecimal MAX = new BigDecimal("999999.99");
    private final OrderRepository orders;

    public OrderService(OrderRepository orders) {
        this.orders = orders;
    }

    @Transactional
    public FoodOrder place(String id, String customer, BigDecimal amount) {
        if (id == null || !id.matches("[A-Za-z0-9-]{1,30}"))
            throw new IllegalArgumentException("Order id must be 1 to 30 letters, digits or -");
        checkCustomer(customer);
        if (amount == null || amount.signum() <= 0 || amount.compareTo(MAX) > 0 || amount.scale() > 2)
            throw new IllegalArgumentException("Amount must be 0.01 to 999999.99 with at most 2 decimals");
        if (orders.existsById(id))
            throw new IllegalStateException("Order already exists: " + id);
        return orders.save(new FoodOrder(id, customer.trim(), amount));
    }

    @Transactional
    public FoodOrder move(String id, Status next) {
        FoodOrder order = get(id);
        if (next == null || !order.getStatus().canMoveTo(next))
            throw new IllegalStateException("Cannot move " + id + " from " + order.getStatus() + " to " + next);
        order.setStatus(next);
        return orders.save(order);
    }

    public FoodOrder get(String id) {
        return orders.findById(id).orElseThrow(() -> new NoSuchElementException("No such order: " + id));
    }

    public BigDecimal totalSpent(String customer) {
        checkCustomer(customer);
        return orders.totalSpent(customer.trim());
    }

    private static void checkCustomer(String customer) {
        if (customer == null || customer.isBlank() || customer.trim().length() > 60)
            throw new IllegalArgumentException("Customer must be 1 to 60 characters");
    }
}
