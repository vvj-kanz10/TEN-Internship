package org.example;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/** Reads settings from app.properties so they are not hard-coded. */
public class Settings {
    private final Properties props;

    public Settings(Properties props) {
        this.props = props;
    }

    public static Settings load() {
        Properties props = new Properties();
        try (InputStream in = Settings.class.getResourceAsStream("/app.properties")) {
            if (in == null) {
                throw new IllegalStateException("app.properties not found");
            }
            props.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Could not read app.properties", e);
        }
        return new Settings(props);
    }

    public String text(String key) {
        String value = props.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing setting: " + key);
        }
        return value.trim();
    }

    public int positiveNumber(String key) {
        String value = text(key);
        try {
            int number = Integer.parseInt(value);
            if (number > 0) {
                return number;
            }
        } catch (NumberFormatException e) {
            // handled by the throw below
        }
        throw new IllegalStateException("Setting " + key + " must be a positive whole number, got: " + value);
    }
}
