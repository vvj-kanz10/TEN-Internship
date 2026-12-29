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

    public int positiveInt(String key) {
        String value = props.getProperty(key);
        if (value == null) {
            throw new IllegalArgumentException("Missing setting: " + key);
        }
        try {
            int number = Integer.parseInt(value.trim());
            if (number > 0) {
                return number;
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Setting is not a number: " + key, e);
        }
        throw new IllegalArgumentException("Setting must be above 0: " + key);
    }
}
