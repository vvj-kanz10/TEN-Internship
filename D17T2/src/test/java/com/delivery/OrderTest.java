package com.delivery;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class OrderTest {
    @Test void standardFeeBoundary() {
        assertEquals(539, new StandardOrder("A", 499).total());
        assertEquals(500, new StandardOrder("B", 500).total());
    }

    @Test void expressAlwaysCharges() {
        assertEquals(1090, new ExpressOrder("A", 1000).total());
    }

    @Test void memberDiscountIsCapped() {
        assertEquals(450, new MemberOrder("A", 500).total());
        assertEquals(1900, new MemberOrder("B", 2000).total());
    }

    @Test void rejectsBadInput() {
        assertThrows(IllegalArgumentException.class, () -> new StandardOrder("", 10));
        assertThrows(IllegalArgumentException.class, () -> new StandardOrder("A", -1));
        assertThrows(IllegalArgumentException.class, () -> new StandardOrder("A", Double.NaN));
    }

    @Test void statusRules() {
        Order o = new ExpressOrder("A", 100);
        assertThrows(IllegalStateException.class, () -> o.moveTo(Status.DELIVERED));
        o.moveTo(Status.PREPARING);
        o.moveTo(Status.OUT_FOR_DELIVERY);
        assertThrows(IllegalStateException.class, () -> o.moveTo(Status.CANCELLED));
        o.moveTo(Status.DELIVERED);
        assertThrows(IllegalStateException.class, () -> o.moveTo(null));
    }

    @Test void badSettingsFailClearly(@TempDir Path dir) throws IOException {
        Path f = Files.writeString(dir.resolve("a.properties"), "record.count=0\nmax.amount=10\n");
        assertThrows(IllegalArgumentException.class, () -> Config.load(f));
        assertThrows(IllegalArgumentException.class, () -> Config.load(dir.resolve("missing")));
    }

    @Test void handles25000Records() {
        var orders = assertTimeout(Duration.ofSeconds(5), () -> Main.generate(new Config(25_000, 100_000)));
        assertEquals(25_000, orders.size());
        assertTrue(Main.run(new Config(25_000, 100_000)).startsWith("Orders: 25000"));
    }
}
