package com.finance;

/** Base account. The balance is private and changes only through deposit and withdraw. */
public abstract class Account implements Reportable {
    private final String id;
    private long balancePaise;

    protected Account(String id) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("id is required");
        this.id = id;
    }

    public String id() {
        return id;
    }

    public long balancePaise() {
        return balancePaise;
    }

    public void deposit(long paise) {
        requirePositive(paise);
        balancePaise = Math.addExact(balancePaise, paise);
    }

    public void withdraw(long paise) {
        requirePositive(paise);
        long next = Math.subtractExact(balancePaise, paise);
        if (next < lowestAllowedPaise()) {
            throw new IllegalStateException("Not enough funds in account " + id);
        }
        balancePaise = next;
    }

    /** Each account type decides how far its balance may fall. */
    protected abstract long lowestAllowedPaise();

    protected abstract String type();

    @Override
    public String report() {
        return type() + " " + id + ": " + balancePaise + " paise";
    }

    private static void requirePositive(long paise) {
        if (paise <= 0) throw new IllegalArgumentException("amount must be more than zero");
    }
}
