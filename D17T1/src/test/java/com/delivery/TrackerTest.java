package com.delivery;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class TrackerTest {
    private final Tracker tracker = new Tracker(1000);

    private static Order order(String id, double amount) {
        return new Order(id, "Asha", amount, Status.PLACED);
    }

    @Test void addsAndFinds() {
        tracker.add(order("A", 250));
        assertEquals(250, tracker.find("A").amount());
    }

    @Test void rejectsBadInput() {
        assertThrows(IllegalArgumentException.class, () -> order(" ", 10));
        assertThrows(IllegalArgumentException.class, () -> order("A", 0));
        assertThrows(IllegalArgumentException.class, () -> order("A", Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> new Order("A", "", 10, Status.PLACED));
    }

    @Test void limitIsInclusive() {
        tracker.add(order("A", 1000));
        assertThrows(IllegalArgumentException.class, () -> tracker.add(order("B", 1000.01)));
    }

    @Test void rejectsDuplicateAndUnknown() {
        tracker.add(order("A", 10));
        assertThrows(IllegalArgumentException.class, () -> tracker.add(order("A", 20)));
        assertThrows(NoSuchElementException.class, () -> tracker.find("Z"));
    }

    @Test void blocksIllegalStatusChange() {
        tracker.add(order("A", 10));
        assertThrows(IllegalStateException.class, () -> tracker.move("A", Status.DELIVERED));
        tracker.move("A", Status.CANCELLED);
        assertThrows(IllegalStateException.class, () -> tracker.move("A", Status.PREPARING));
    }

    @Test void badSettingsFailClearly(@TempDir Path dir) throws IOException {
        Path f = Files.writeString(dir.resolve("a.properties"), "record.count=abc\nmax.amount=10\n");
        assertThrows(IllegalArgumentException.class, () -> Config.load(f));
        assertThrows(IllegalArgumentException.class, () -> Config.load(dir.resolve("missing")));
    }

    @Test void handles25000Records() {
        String report = assertTimeout(Duration.ofSeconds(5), () -> Main.run(new Config(25_000, 100_000)));
        assertTrue(report.startsWith("Orders: 25000"));
    }
}
