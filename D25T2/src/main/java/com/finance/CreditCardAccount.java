package com.finance;

public class CreditCardAccount extends Account {
    private final long limitPaise;

    public CreditCardAccount(String id, long limitPaise) {
        super(id);
        if (limitPaise <= 0) throw new IllegalArgumentException("limit must be more than zero");
        this.limitPaise = limitPaise;
    }

    @Override
    protected long lowestAllowedPaise() {
        return -limitPaise;
    }

    @Override
    protected String type() {
        return "Credit card";
    }
}
