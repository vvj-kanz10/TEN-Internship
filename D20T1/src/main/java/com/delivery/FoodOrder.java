package com.delivery;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "food_orders", indexes = @Index(name = "idx_order_customer", columnList = "customer"))
public class FoodOrder {
    @Id
    @Column(length = 30)
    private String id;

    @Column(nullable = false, length = 60)
    private String customer;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status;

    /** Null until first saved, so JPA inserts new orders without looking them up first. */
    @Version
    private Long version;

    protected FoodOrder() { }

    public FoodOrder(String id, String customer, BigDecimal amount) {
        this.id = id;
        this.customer = customer;
        this.amount = amount;
        this.status = Status.PLACED;
    }

    void setStatus(Status next) { this.status = next; }

    public String getId() { return id; }
    public String getCustomer() { return customer; }
    public BigDecimal getAmount() { return amount; }
    public Status getStatus() { return status; }
}
