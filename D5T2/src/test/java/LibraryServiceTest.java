import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LibraryServiceTest {
    private final LibraryService service = new LibraryService();
    private final Book book = new Book("B1", "Clean Code", "Robert C. Martin");

    @BeforeEach
    void setUp() {
        service.add(book);
        service.add(new Dvd("D1", "Interstellar"));
    }

    @Test
    void borrowingTwiceFails() {
        assertTrue(service.borrow("B1"));
        assertFalse(service.borrow("B1"));
    }

    @Test
    void eachTypeHasItsOwnLateFee() {
        service.borrow("B1");
        service.borrow("D1");
        assertEquals(6, service.giveBack("B1", 3));
        assertEquals(15, service.giveBack("D1", 3));
    }

    @Test
    void badReturnDoesNotChangeTheItem() {
        service.borrow("B1");
        assertEquals(-1, service.giveBack("B1", -1));
        assertFalse(book.isAvailable());
    }

    @Test
    void unknownIdAndNotBorrowedAreHandled() {
        assertFalse(service.borrow("X9"));
        assertEquals(-1, service.giveBack("B1", 0));
    }

    @Test
    void rejectsBadItems() {
        assertThrows(IllegalArgumentException.class, () -> new Book("B2", " ", "A"));
        assertThrows(IllegalArgumentException.class, () -> service.add(new Dvd("B1", "Copy")));
    }
}
