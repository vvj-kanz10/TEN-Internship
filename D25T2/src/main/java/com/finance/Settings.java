package com.finance;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Settings read from config/application.properties, so values can change without editing code. */
public record Settings(int recordCount, long monthlyBudgetPaise) {

    public static Settings load(Path file) {
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(file)) {
            p.load(r);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read settings file: " + file, e);
        }
        return from(p);
    }

    static Settings from(Properties p) {
        return new Settings(
                (int) positive(p, "records.count", 1_000_000),
                positive(p, "budget.monthly.paise", Long.MAX_VALUE));
    }

    private static long positive(Properties p, String key, long max) {
        String raw = p.getProperty(key);
        if (raw == null) {
            throw new IllegalStateException("Missing setting: " + key);
        }
        try {
            long value = Long.parseLong(raw.trim());
            if (value <= 0 || value > max) {
                throw new IllegalStateException("Setting out of range: " + key);
            }
            return value;
        } catch (NumberFormatException e) {
            throw new IllegalStateException("Setting is not a number: " + key, e);
        }
    }
}
