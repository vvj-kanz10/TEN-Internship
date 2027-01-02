package com.finance;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;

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
        Ledger ledger = new Ledger();
        Category[] categories = Category.values();

        long start = System.nanoTime();
        for (int i = 0; i < settings.recordCount(); i++) {
            ledger.add(new Transaction("T" + i, LocalDate.of(2026, 1, 1).plusDays(i % 365),
                    categories[i % categories.length], 100 + i % 5000));
        }
        timing("Save " + settings.recordCount() + " records", start);

        start = System.nanoTime();
        ledger.find("T" + (settings.recordCount() - 1));
        timing("One lookup by id", start);

        start = System.nanoTime();
        long balance = ledger.balancePaise();
        timing("Balance", start);

        YearMonth month = YearMonth.of(2026, 1);
        start = System.nanoTime();
        boolean over = ledger.overBudget(month, settings.monthlyBudgetPaise());
        timing("Monthly budget check", start);

        System.out.println("Records: " + ledger.size());
        System.out.println("Balance (paise): " + balance);
        System.out.println("Over budget in " + month + ": " + over);
    }

    private static void timing(String step, long start) {
        System.out.println("TIMING " + step + ": " + (System.nanoTime() - start) / 1_000_000 + " ms");
    }
}
