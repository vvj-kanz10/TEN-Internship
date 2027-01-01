package com.attendance;

import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Reads numbers from config/application.properties so they are not hard-coded. */
public class Settings {
    private final Properties props = new Properties();

    public Settings(Path file) {
        try (Reader reader = Files.newBufferedReader(file)) {
            props.load(reader);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read settings file: " + file, e);
        }
    }

    public int intBetween(String key, int min, int max) {
        String value = props.getProperty(key);
        if (value == null) {
            throw new IllegalArgumentException("Missing setting: " + key);
        }
        int number;
        try {
            number = Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Setting is not a number: " + key, e);
        }
        if (number < min || number > max) {
            throw new IllegalArgumentException(key + " must be " + min + " to " + max);
        }
        return number;
    }
}
