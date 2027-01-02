package com.finance;

import java.time.LocalDate;

/** One money movement. Amounts are whole paise, so there are no rounding errors. */
public record Transaction(String id, LocalDate date, Category category, long amountPaise) {
    public Transaction {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("id is required");
        if (date == null) throw new IllegalArgumentException("date is required");
        if (category == null) throw new IllegalArgumentException("category is required");
        if (amountPaise <= 0) throw new IllegalArgumentException("amount must be more than zero");
    }

    public boolean isIncome() {
        return category == Category.SALARY;
    }
}
