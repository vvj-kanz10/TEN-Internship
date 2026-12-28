package com.delivery;

import java.math.BigDecimal;

public record Order(String id, String owner, BigDecimal amount, Status status) {
    public Order withStatus(Status next) {
        return new Order(id, owner, amount, next);
    }
}
