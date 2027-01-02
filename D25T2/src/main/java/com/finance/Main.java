package com.finance;

import java.nio.file.Path;

public class Main {
    public static void main(String[] args) {
        try {
            run();
        } catch (IllegalStateException | IllegalArgumentException e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }

    private static void run() {
        Settings settings = Settings.load(Path.of("config", "application.properties"));
        int count = settings.recordCount();
        Portfolio portfolio = new Portfolio();

        long start = System.nanoTime();
        for (int i = 0; i < count; i++) {
            Account a = switch (i % 3) {
                case 0 -> new SavingsAccount("A" + i);
                case 1 -> new CreditCardAccount("A" + i, settings.monthlyBudgetPaise());
                default -> new CashWallet("A" + i);
            };
            a.deposit(100_000);
            portfolio.add(a);
        }
        timing("Create " + count + " accounts", start);

        start = System.nanoTime();
        portfolio.find("A" + (count - 1));
        timing("One lookup by id", start);

        start = System.nanoTime();
        long netWorth = portfolio.netWorthPaise();
        long interest = portfolio.monthlyInterestPaise();
        timing("Net worth and interest", start);

        System.out.println(portfolio.find("A0").report());
        System.out.println("Accounts: " + portfolio.size());
        System.out.println("Net worth (paise): " + netWorth);
        System.out.println("Monthly interest (paise): " + interest);
    }

    private static void timing(String step, long start) {
        System.out.println("TIMING " + step + ": " + (System.nanoTime() - start) / 1_000_000 + " ms");
    }
}
