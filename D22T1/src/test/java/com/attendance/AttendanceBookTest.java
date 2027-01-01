package com.attendance;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AttendanceBookTest {
    private final LocalDate today = LocalDate.now();
    private final AttendanceBook book = new AttendanceBook();

    private AttendanceRecord rec(String student, int daysAgo, Status status) {
        return AttendanceRecord.of(student, today.minusDays(daysAgo), status);
    }

    @Test
    void rangeIsSortedAndIncludesBothEnds() {
        book.mark(rec("S0002", 1, Status.PRESENT));
        book.mark(rec("S0001", 1, Status.PRESENT));
        book.mark(rec("S0001", 3, Status.ABSENT));
        book.mark(rec("S0001", 9, Status.ABSENT));
        var found = book.between(today.minusDays(3), today.minusDays(1));
        assertEquals(3, found.size());
        assertEquals(today.minusDays(3), found.get(0).date());
        assertEquals("S0001", found.get(1).studentId());
    }

    @Test
    void duplicateIsRefusedAndDeleteUpdatesIndexes() {
        AttendanceRecord r = rec("S0001", 1, Status.PRESENT);
        book.mark(r);
        assertThrows(IllegalStateException.class, () -> book.mark(r));
        assertTrue(book.remove(r.id()));
        assertFalse(book.remove(r.id()));
        assertTrue(book.between(today.minusDays(5), today).isEmpty());
        assertTrue(book.studentsBelow(75).isEmpty());
    }

    @Test
    void badInputIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> rec("abc", 1, Status.PRESENT));
        assertThrows(IllegalArgumentException.class, () -> rec("S0001", -1, Status.PRESENT));
        assertThrows(IllegalArgumentException.class, () -> rec("S0001", 1, null));
        assertThrows(IllegalArgumentException.class, () -> book.between(today, today.minusDays(1)));
        assertThrows(IllegalArgumentException.class, () -> book.percentage("S9999"));
    }

    @Test
    void badSettingsAreRejected(@TempDir Path dir) throws IOException {
        Path file = Files.writeString(dir.resolve("a.properties"), "records=abc\nlimit=500\n");
        Settings settings = new Settings(file);
        assertThrows(IllegalArgumentException.class, () -> settings.intBetween("records", 1, 10));
        assertThrows(IllegalArgumentException.class, () -> settings.intBetween("limit", 1, 100));
        assertThrows(IllegalArgumentException.class, () -> settings.intBetween("missing", 1, 10));
    }

    @Test
    void handlesFiftyThousandRecords() {
        for (int i = 0; i < 50_000; i++) {
            book.mark(rec(String.format("S%04d", i / 100 + 1), i % 100 + 1, Status.PRESENT));
        }
        assertEquals(50_000, book.size());
        assertEquals(100.0, book.percentage("S0500"));
    }
}
