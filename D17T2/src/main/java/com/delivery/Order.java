package com.delivery;

/** Base class. Fields are private and status changes only through moveTo(). */
public abstract class Order {
    private final String id;
    private final double foodAmount;
    private Status status = Status.PLACED;

    protected Order(String id, double foodAmount) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Order id is required");
        if (!(foodAmount > 0) || Double.isInfinite(foodAmount))
            throw new IllegalArgumentException("Food amount must be positive");
        this.id = id;
        this.foodAmount = foodAmount;
    }

    public abstract double deliveryFee();

    public double total() {
        double discount = this instanceof Discountable d ? d.discount() : 0;
        return foodAmount - discount + deliveryFee();
    }

    public void moveTo(Status next) {
        if (next == null || !status.canMoveTo(next))
            throw new IllegalStateException("Cannot move " + id + " from " + status + " to " + next);
        status = next;
    }

    public String id() { return id; }
    public double foodAmount() { return foodAmount; }
    public Status status() { return status; }
}
