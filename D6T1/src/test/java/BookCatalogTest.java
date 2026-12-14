import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class BookCatalogTest {
    private final BookCatalog catalog = new BookCatalog();

    @Test
    void emptyCatalogReturnsEmptyResults() {
        assertEquals(0, catalog.size());
        assertTrue(catalog.sortedByTitle().isEmpty());
        assertTrue(catalog.authors().isEmpty());
    }

    @Test
    void emptyInputIsRejected() {
        assertFalse(Main.add(catalog, "", "Title", "Author", "2000"));
        assertFalse(Main.add(catalog, "1", "  ", "Author", "2000"));
        assertFalse(Main.add(catalog, "1", "Title", null, "2000"));
        assertFalse(Main.add(catalog, "1", "Title", "Author", ""));
    }

    @Test
    void wrongTypeAndOutOfRangeYearAreRejected() {
        assertFalse(Main.add(catalog, "1", "Title", "Author", "abc"));
        assertFalse(Main.add(catalog, "1", "Title", "Author", "99999999999"));
        assertFalse(Main.add(catalog, "1", "Title", "Author", "1200"));
        assertEquals(0, catalog.size());
    }

    @Test
    void handlesVeryLargeData() {
        for (int i = 0; i < 100_000; i++) {
            catalog.add(new Book("isbn" + i, "Title " + i, "Author " + (i % 50), 2000));
        }
        assertEquals(100_000, catalog.size());
        assertEquals(50, catalog.authors().size());
        assertTrue(Main.add(catalog, "big", "x".repeat(1_000_000), "Author 0", "2000"));
    }

    @Test
    void sortsByTitleIgnoringCase() {
        catalog.add(new Book("1", "zebra", "A", 2000));
        catalog.add(new Book("2", "Apple", "a", 2000));
        assertEquals(List.of("Apple", "zebra"), catalog.sortedByTitle().stream().map(Book::title).toList());
        assertEquals(1, catalog.authors().size());
    }

    @Test
    void repositoryFindsDeletesAndRejectsNull() {
        Repository<Integer, String> repo = new Repository<>(String::length);
        repo.save("ab");
        assertEquals(Optional.of("ab"), repo.findById(2));
        assertTrue(repo.delete(2));
        assertFalse(repo.delete(2));
        assertThrows(IllegalArgumentException.class, () -> repo.save(null));
        assertThrows(IllegalArgumentException.class, () -> { repo.save("cd"); repo.save("ef"); });
    }
}
