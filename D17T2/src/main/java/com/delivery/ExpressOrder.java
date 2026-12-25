package com.delivery;

/** Faster delivery, always charged. */
public class ExpressOrder extends Order {
    public ExpressOrder(String id, double amount) {
        super(id, amount);
    }

    @Override public double deliveryFee() {
        return 90;
    }
}
