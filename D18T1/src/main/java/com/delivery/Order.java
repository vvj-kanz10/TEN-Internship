package com.delivery;

public record Order(String id, String customer, double amount, Status status) implements Identifiable<String> {
    public Order {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Order id is required");
        if (customer == null || customer.isBlank()) throw new IllegalArgumentException("Customer is required");
        if (!(amount > 0) || Double.isInfinite(amount)) throw new IllegalArgumentException("Amount must be positive");
        if (status == null) throw new IllegalArgumentException("Status is required");
    }

    public Order withStatus(Status next) {
        return new Order(id, customer, amount, next);
    }
}
