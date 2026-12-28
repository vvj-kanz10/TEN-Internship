package com.delivery;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "food_orders", indexes = @Index(name = "idx_order_status", columnList = "status"))
public class FoodOrder {
    @Id @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String code;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Customer customer;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status;

    protected FoodOrder() { }

    public FoodOrder(String code, Customer customer, BigDecimal amount, Status status) {
        if (code == null || !code.matches("[A-Za-z0-9-]{1,30}"))
            throw new IllegalArgumentException("Order code must be 1 to 30 letters, digits or -");
        if (customer == null || status == null)
            throw new IllegalArgumentException("Customer and status are required");
        if (amount == null || amount.signum() <= 0 || amount.compareTo(new BigDecimal("999999.99")) > 0)
            throw new IllegalArgumentException("Amount must be between 0.01 and 999999.99");
        this.code = code;
        this.customer = customer;
        this.amount = amount;
        this.status = status;
    }

    public void moveTo(Status next) {
        if (next == null || !status.canMoveTo(next))
            throw new IllegalStateException("Cannot move " + code + " from " + status + " to " + next);
        status = next;
    }

    public String getCode() { return code; }
    public Customer getCustomer() { return customer; }
    public BigDecimal getAmount() { return amount; }
    public Status getStatus() { return status; }
}
