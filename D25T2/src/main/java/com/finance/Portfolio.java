package com.finance;

import java.util.LinkedHashMap;
import java.util.Map;

/** All of one person's accounts. Works with any Account type. */
public class Portfolio {
    private final Map<String, Account> accounts = new LinkedHashMap<>();

    public void add(Account a) {
        if (accounts.putIfAbsent(a.id(), a) != null) {
            throw new IllegalArgumentException("Duplicate account: " + a.id());
        }
    }

    public Account find(String id) {
        Account a = accounts.get(id);
        if (a == null) throw new IllegalArgumentException("No account: " + id);
        return a;
    }

    public long netWorthPaise() {
        return accounts.values().stream().mapToLong(Account::balancePaise).sum();
    }

    public long monthlyInterestPaise() {
        return accounts.values().stream()
                .filter(InterestBearing.class::isInstance)
                .mapToLong(a -> ((InterestBearing) a).monthlyInterestPaise())
                .sum();
    }

    public int size() {
        return accounts.size();
    }
}
