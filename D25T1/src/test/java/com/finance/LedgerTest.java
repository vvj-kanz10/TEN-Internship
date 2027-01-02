package com.finance;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Properties;
import org.junit.jupiter.api.Test;

class LedgerTest {
    private static final LocalDate DAY = LocalDate.of(2026, 1, 31);

    private static Transaction tx(String id, Category c, long paise) {
        return new Transaction(id, DAY, c, paise);
    }

    @Test
    void balanceIsIncomeMinusSpending() {
        Ledger l = new Ledger();
        l.add(tx("1", Category.SALARY, 1000));
        l.add(tx("2", Category.FOOD, 300));
        assertEquals(700, l.balancePaise());
    }

    @Test
    void budgetIsOnlyExceededAboveTheLimit() {
        Ledger l = new Ledger();
        l.add(tx("1", Category.RENT, 500));
        assertFalse(l.overBudget(YearMonth.of(2026, 1), 500));
        assertTrue(l.overBudget(YearMonth.of(2026, 1), 499));
        assertTrue(l.spending(YearMonth.of(2026, 2)).isEmpty());
    }

    @Test
    void rejectsBadInputAndDuplicates() {
        Ledger l = new Ledger();
        l.add(tx("1", Category.FOOD, 1));
        assertThrows(IllegalArgumentException.class, () -> l.add(tx("1", Category.FOOD, 1)));
        assertThrows(IllegalArgumentException.class, () -> tx(" ", Category.FOOD, 1));
        assertThrows(IllegalArgumentException.class, () -> tx("2", Category.FOOD, 0));
        assertThrows(IllegalArgumentException.class, () -> l.find("missing"));
    }

    @Test
    void rejectsBadSettings() {
        Properties p = new Properties();
        assertThrows(IllegalStateException.class, () -> Settings.from(p));
        p.setProperty("records.count", "abc");
        assertThrows(IllegalStateException.class, () -> Settings.from(p));
        p.setProperty("records.count", "-5");
        assertThrows(IllegalStateException.class, () -> Settings.from(p));
    }

    @Test
    void handles65000Records() {
        Ledger l = new Ledger();
        for (int i = 0; i < 65_000; i++) l.add(tx("T" + i, Category.OTHER, 1));
        assertEquals(65_000, l.size());
        assertEquals(-65_000, l.balancePaise());
    }
}
