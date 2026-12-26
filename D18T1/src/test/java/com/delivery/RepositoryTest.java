package com.delivery;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class RepositoryTest {
    private final OrderRepository repo = new OrderRepository(1000);

    private static Order order(String id, double amount) {
        return new Order(id, "Asha", amount, Status.PLACED);
    }

    @Test void listStaysSortedByIdAndAmount() {
        repo.add(order("B", 50));
        repo.add(order("C", 10));
        repo.add(order("A", 30));
        assertEquals(List.of("A", "B", "C"), repo.findAll().stream().map(Order::id).toList());
        assertEquals(List.of("B", "A"), repo.top(2).stream().map(Order::id).toList());
    }

    @Test void duplicatesAreRejectedAndBulkAddIsAllOrNothing() {
        repo.add(order("A", 10));
        assertThrows(IllegalArgumentException.class, () -> repo.add(order("A", 20)));
        assertThrows(IllegalArgumentException.class,
                () -> repo.addAll(List.of(order("B", 10), order("B", 20))));
        assertEquals(1, repo.size());
    }

    @Test void indexesFollowUpdatesAndDeletes() {
        repo.add(order("A", 10));
        repo.move("A", Status.PREPARING);
        assertTrue(repo.withStatus(Status.PLACED).isEmpty());
        assertEquals(1, repo.withStatus(Status.PREPARING).size());
        repo.delete("A");
        assertTrue(repo.withStatus(Status.PREPARING).isEmpty());
        assertTrue(repo.customers().isEmpty());
        assertTrue(repo.top(5).isEmpty());
    }

    @Test void missingAndIllegalOperationsFail() {
        assertThrows(NoSuchElementException.class, () -> repo.get("nope"));
        assertThrows(NoSuchElementException.class, () -> repo.delete("nope"));
        repo.add(order("A", 10));
        assertThrows(IllegalStateException.class, () -> repo.move("A", Status.DELIVERED));
        assertThrows(IllegalArgumentException.class, () -> repo.top(-1));
    }

    @Test void badInputIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> order(" ", 10));
        assertThrows(IllegalArgumentException.class, () -> order("A", 0));
        assertThrows(IllegalArgumentException.class, () -> order("A", Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> repo.add(order("A", 1001)));
    }

    @Test void badSettingsAreRejected(@TempDir Path dir) throws IOException {
        Path file = Files.writeString(dir.resolve("a.properties"), "record.count=abc\nmax.amount=10\n");
        assertThrows(IllegalArgumentException.class, () -> Config.load(file));
        assertThrows(IllegalArgumentException.class, () -> Config.load(dir.resolve("missing")));
    }

    @Test void handlesThirtyThousandRecords() {
        String report = Main.run(new Config(30_000, 100_000));
        assertTrue(report.contains("Orders: 30000, preparing: 1000"), report);
    }
}
