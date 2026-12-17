package org.example;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AppointmentBookTest {
    private final AppointmentBook book = new AppointmentBook(3);

    @Test
    void booksAFreeSlot() {
        assertEquals("Booked slot 1 for Anu", book.book("  Anu ", 1));
        assertEquals(2, book.freeSlots());
    }

    @Test
    void refusesDoubleBooking() {
        book.book("Anu", 1);
        assertThrows(IllegalStateException.class, () -> book.book("Ravi", 1));
    }

    @Test
    void acceptsFirstAndLastSlot() {
        book.book("Anu", 1);
        book.book("Ravi", 3);
        assertEquals(1, book.freeSlots());
    }

    @Test
    void rejectsBadInput() {
        assertThrows(IllegalArgumentException.class, () -> book.book(null, 1));
        assertThrows(IllegalArgumentException.class, () -> book.book("  ", 1));
        assertThrows(IllegalArgumentException.class, () -> book.book("Anu", 0));
        assertThrows(IllegalArgumentException.class, () -> book.book("Anu", 4));
        assertThrows(IllegalArgumentException.class, () -> new AppointmentBook(0));
        assertEquals(3, book.freeSlots());
    }
}
