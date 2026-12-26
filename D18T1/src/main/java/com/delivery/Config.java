package com.delivery;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Settings read from a file, so nothing needs changing in the code. */
public record Config(int recordCount, double maxAmount) {

    public static Config load(Path file) {
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(file)) {
            p.load(r);
        } catch (IOException e) {
            throw new IllegalArgumentException("Cannot read settings file: " + file);
        }
        int count = (int) number(p, "record.count", 1, 1_000_000);
        double max = number(p, "max.amount", 1, 10_000_000);
        return new Config(count, max);
    }

    private static double number(Properties p, String key, double min, double max) {
        String text = p.getProperty(key);
        if (text == null) throw new IllegalArgumentException("Missing setting: " + key);
        double value;
        try {
            value = Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(key + " must be a number, got: " + text);
        }
        if (!(value >= min && value <= max))
            throw new IllegalArgumentException(key + " must be between " + min + " and " + max);
        return value;
    }
}
