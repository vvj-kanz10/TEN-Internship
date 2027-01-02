package com.finance;

public class SavingsAccount extends Account implements InterestBearing {
    private static final int ANNUAL_RATE_PERCENT = 4;

    public SavingsAccount(String id) {
        super(id);
    }

    @Override
    protected long lowestAllowedPaise() {
        return 0;
    }

    @Override
    protected String type() {
        return "Savings";
    }

    @Override
    public long monthlyInterestPaise() {
        return balancePaise() * ANNUAL_RATE_PERCENT / 1200;
    }
}
