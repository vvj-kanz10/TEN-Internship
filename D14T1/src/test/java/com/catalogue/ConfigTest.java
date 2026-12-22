package com.catalogue;

import static org.junit.jupiter.api.Assertions.*;

import com.catalogue.config.AppConfig;
import com.catalogue.config.ConfigException;
import java.nio.file.Path;
import java.util.Properties;
import org.junit.jupiter.api.Test;

class ConfigTest {
    private AppConfig with(String key, String value) {
        Properties p = new Properties();
        p.setProperty(key, value);
        return AppConfig.of(p);
    }

    @Test void missingFileFallsBackToDefaults() {
        AppConfig c = AppConfig.fromFile(Path.of("does/not/exist.properties"));
        assertEquals(5000, c.getInt("catalogue.record.count", 5000, 1, 10));
    }

    @Test void readsValue() { assertEquals(7, with("k", " 7 ").getInt("k", 1, 1, 10)); }

    @Test void rejectsNonNumber() {
        assertThrows(ConfigException.class, () -> with("k", "abc").getInt("k", 1, 1, 10));
    }

    @Test void rejectsOutOfRange() {
        assertThrows(ConfigException.class, () -> with("k", "0").getInt("k", 1, 1, 10));
        assertThrows(ConfigException.class, () -> with("k", "11").getInt("k", 1, 1, 10));
    }
}
