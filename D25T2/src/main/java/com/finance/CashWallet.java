package com.finance;

public class CashWallet extends Account {
    public CashWallet(String id) {
        super(id);
    }

    @Override
    protected long lowestAllowedPaise() {
        return 0;
    }

    @Override
    protected String type() {
        return "Cash";
    }
}
