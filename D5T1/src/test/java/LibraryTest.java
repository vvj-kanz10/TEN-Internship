import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LibraryTest {
    private final Library library = new Library();

    @Test
    void addsAndTrimsTitle() {
        library.addBook("  Clean Code  ");
        assertEquals(List.of("Clean Code"), library.books());
    }

    @Test
    void rejectsEmptyAndNull() {
        assertThrows(IllegalArgumentException.class, () -> library.addBook("   "));
        assertThrows(IllegalArgumentException.class, () -> library.addBook(null));
    }

    @Test
    void rejectsTooLongTitle() {
        assertThrows(IllegalArgumentException.class, () -> library.addBook("a".repeat(101)));
    }

    @Test
    void rejectsDuplicateIgnoringCase() {
        library.addBook("Clean Code");
        assertThrows(IllegalArgumentException.class, () -> library.addBook("CLEAN CODE"));
    }

    @Test
    void badInputDoesNotCrashTheProgram() {
        assertFalse(Main.tryAdd(library, ""));
        assertTrue(Main.tryAdd(library, "Effective Java"));
    }
}
