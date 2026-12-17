package org.example;

import org.junit.jupiter.api.Test;

import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

class SettingsTest {
    private Settings with(String value) {
        Properties p = new Properties();
        p.setProperty("key", value);
        return new Settings(p);
    }

    @Test
    void loadsFile() {
        assertNotNull(Settings.load().text("hospital.name"));
    }

    @Test
    void readsNumber() {
        assertEquals(5, with(" 5 ").positiveNumber("key"));
    }

    @Test
    void rejectsBadValues() {
        assertThrows(IllegalStateException.class, () -> with("abc").positiveNumber("key"));
        assertThrows(IllegalStateException.class, () -> with("0").positiveNumber("key"));
        assertThrows(IllegalStateException.class, () -> with("  ").text("key"));
        assertThrows(IllegalStateException.class, () -> with("x").text("missing"));
    }
}
