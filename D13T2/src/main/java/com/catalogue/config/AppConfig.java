package com.catalogue.config;

import java.io.IOException;
import java.math.BigDecimal;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Reads settings from an external properties file. Falls back to safe defaults if the file is absent. */
public final class AppConfig {
    public static final String DEFAULT_PATH = "config/application.properties";

    private final Properties props;

    private AppConfig(Properties props) { this.props = props; }

    /** Resolution order: -Dcatalogue.config, env CATALOGUE_CONFIG, ./config/application.properties. */
    public static AppConfig load() {
        String path = System.getProperty("catalogue.config");
        if (path == null || path.isBlank()) path = System.getenv("CATALOGUE_CONFIG");
        if (path == null || path.isBlank()) path = DEFAULT_PATH;
        return fromFile(Path.of(path));
    }

    public static AppConfig fromFile(Path file) {
        Properties p = new Properties();
        if (Files.isRegularFile(file)) {
            try (InputStream in = Files.newInputStream(file)) {
                p.load(in);
            } catch (IOException e) {
                throw new ConfigException("Cannot read config file: " + file, e);
            }
        }
        return new AppConfig(p);
    }

    public static AppConfig of(Properties p) { return new AppConfig(p); }

    public String getString(String key, String defaultValue) {
        String v = props.getProperty(key);
        return (v == null || v.isBlank()) ? defaultValue : v.trim();
    }

    public int getInt(String key, int defaultValue, int min, int max) {
        String v = props.getProperty(key);
        if (v == null || v.isBlank()) return defaultValue;
        int n;
        try {
            n = Integer.parseInt(v.trim());
        } catch (NumberFormatException e) {
            throw new ConfigException("Setting '" + key + "' must be a whole number, got: " + v);
        }
        if (n < min || n > max) {
            throw new ConfigException("Setting '" + key + "' must be between " + min + " and " + max + ", got: " + n);
        }
        return n;
    }

    public long getLong(String key, long defaultValue, long min, long max) {
        String v = props.getProperty(key);
        if (v == null || v.isBlank()) return defaultValue;
        long n;
        try {
            n = Long.parseLong(v.trim());
        } catch (NumberFormatException e) {
            throw new ConfigException("Setting '" + key + "' must be a whole number, got: " + v);
        }
        if (n < min || n > max) {
            throw new ConfigException("Setting '" + key + "' must be between " + min + " and " + max + ", got: " + n);
        }
        return n;
    }

    public BigDecimal getDecimal(String key, BigDecimal defaultValue, BigDecimal min, BigDecimal max) {
        String v = props.getProperty(key);
        if (v == null || v.isBlank()) return defaultValue;
        BigDecimal n;
        try {
            n = new BigDecimal(v.trim());
        } catch (NumberFormatException e) {
            throw new ConfigException("Setting '" + key + "' must be a number, got: " + v);
        }
        if (n.compareTo(min) < 0 || n.compareTo(max) > 0) {
            throw new ConfigException("Setting '" + key + "' must be between " + min + " and " + max + ", got: " + n);
        }
        return n;
    }
}
