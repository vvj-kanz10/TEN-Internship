package com.delivery;

/** Flat 40 fee, free from 500 upwards. */
public class StandardOrder extends Order {
    public StandardOrder(String id, double amount) {
        super(id, amount);
    }

    @Override public double deliveryFee() {
        return foodAmount() >= 500 ? 0 : 40;
    }
}
