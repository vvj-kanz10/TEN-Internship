package com.delivery;

/** Members get 10% off food (up to 100) and free delivery. */
public class MemberOrder extends Order implements Discountable {
    public MemberOrder(String id, double amount) {
        super(id, amount);
    }

    @Override public double deliveryFee() {
        return 0;
    }

    @Override public double discount() {
        return Math.min(foodAmount() * 0.10, 100);
    }
}
