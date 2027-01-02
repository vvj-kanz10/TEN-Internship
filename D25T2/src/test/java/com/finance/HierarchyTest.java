package com.finance;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class HierarchyTest {

    @Test
    void creditCardCanGoNegativeOnlyUpToItsLimit() {
        Account card = new CreditCardAccount("C", 500);
        card.withdraw(500);
        assertEquals(-500, card.balancePaise());
        assertThrows(IllegalStateException.class, () -> card.withdraw(1));
    }

    @Test
    void savingsAndCashCannotGoNegative() {
        assertThrows(IllegalStateException.class, () -> new SavingsAccount("S").withdraw(1));
        assertThrows(IllegalStateException.class, () -> new CashWallet("W").withdraw(1));
    }

    @Test
    void onlySavingsEarnsInterest() {
        Portfolio p = new Portfolio();
        Account s = new SavingsAccount("S");
        Account w = new CashWallet("W");
        s.deposit(120_000);
        w.deposit(120_000);
        p.add(s);
        p.add(w);
        assertEquals(400, p.monthlyInterestPaise());
        assertEquals(240_000, p.netWorthPaise());
    }

    @Test
    void rejectsBadInput() {
        Portfolio p = new Portfolio();
        p.add(new CashWallet("W"));
        assertThrows(IllegalArgumentException.class, () -> p.add(new SavingsAccount("W")));
        assertThrows(IllegalArgumentException.class, () -> p.find("missing"));
        assertThrows(IllegalArgumentException.class, () -> new CashWallet(" "));
        assertThrows(IllegalArgumentException.class, () -> new CashWallet("X").deposit(0));
        assertThrows(IllegalArgumentException.class, () -> new CreditCardAccount("C", 0));
    }

    @Test
    void handles65000Accounts() {
        Portfolio p = new Portfolio();
        for (int i = 0; i < 65_000; i++) {
            Account a = new CashWallet("W" + i);
            a.deposit(1);
            p.add(a);
        }
        assertEquals(65_000, p.size());
        assertEquals(65_000, p.netWorthPaise());
    }
}
