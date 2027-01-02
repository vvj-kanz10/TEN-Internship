package com.finance;

import java.time.YearMonth;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

/** Keeps transactions, looked up by id. */
public class Ledger {
    private final Map<String, Transaction> byId = new HashMap<>();

    public void add(Transaction t) {
        if (byId.putIfAbsent(t.id(), t) != null) {
            throw new IllegalArgumentException("Duplicate id: " + t.id());
        }
    }

    public Transaction find(String id) {
        Transaction t = byId.get(id);
        if (t == null) throw new IllegalArgumentException("No transaction with id: " + id);
        return t;
    }

    public int size() {
        return byId.size();
    }

    /** Income minus spending. */
    public long balancePaise() {
        long total = 0;
        for (Transaction t : byId.values()) {
            total = Math.addExact(total, t.isIncome() ? t.amountPaise() : -t.amountPaise());
        }
        return total;
    }

    /** Spending per category for one month. */
    public Map<Category, Long> spending(YearMonth month) {
        Map<Category, Long> totals = new EnumMap<>(Category.class);
        for (Transaction t : byId.values()) {
            if (!t.isIncome() && YearMonth.from(t.date()).equals(month)) {
                totals.merge(t.category(), t.amountPaise(), Math::addExact);
            }
        }
        return totals;
    }

    public boolean overBudget(YearMonth month, long budgetPaise) {
        return spending(month).values().stream().mapToLong(Long::longValue).sum() > budgetPaise;
    }
}
