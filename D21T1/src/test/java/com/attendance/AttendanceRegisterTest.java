package com.attendance;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AttendanceRegisterTest {
    private final LocalDate today = LocalDate.now();
    private final AttendanceRegister register = new AttendanceRegister();

    private AttendanceRecord record(String id, int daysAgo, Status status) {
        return new AttendanceRecord(id, today.minusDays(daysAgo), status);
    }

    @Test
    void calculatesPercentage() {
        register.mark(record("S1", 0, Status.PRESENT));
        register.mark(record("S1", 1, Status.ABSENT));
        assertEquals(50.0, register.percentage("S1"));
        assertEquals(1, register.countBelow(75));
    }

    @Test
    void rejectsBadInput() {
        assertThrows(IllegalArgumentException.class, () -> record(" ", 0, Status.PRESENT));
        assertThrows(IllegalArgumentException.class, () -> record(null, 0, Status.PRESENT));
        assertThrows(IllegalArgumentException.class, () -> record("S1", -1, Status.PRESENT));
        assertThrows(IllegalArgumentException.class, () -> record("S1", 0, null));
    }

    @Test
    void rejectsDuplicateAndUnknownStudent() {
        register.mark(record("S1", 0, Status.PRESENT));
        assertThrows(IllegalStateException.class, () -> register.mark(record("S1", 0, Status.ABSENT)));
        assertEquals(1, register.size());
        assertThrows(IllegalArgumentException.class, () -> register.percentage("S2"));
    }

    @Test
    void emptyRegisterHasNobodyBelowMinimum() {
        assertEquals(0, register.countBelow(75));
    }

    @Test
    void handles45000Records() {
        for (int s = 0; s < 900; s++) {
            for (int day = 0; day < 50; day++) {
                register.mark(record("S" + s, day, Status.PRESENT));
            }
        }
        assertEquals(45_000, register.size());
    }

    @Test
    void rejectsBadSettings(@TempDir Path dir) throws IOException {
        Path file = Files.writeString(dir.resolve("a.properties"), "students=abc\ndays=0\n");
        Settings settings = new Settings(file);
        assertThrows(IllegalArgumentException.class, () -> settings.positiveInt("students"));
        assertThrows(IllegalArgumentException.class, () -> settings.positiveInt("days"));
        assertThrows(IllegalArgumentException.class, () -> settings.positiveInt("missing"));
    }
}
