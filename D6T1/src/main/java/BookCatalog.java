import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/** Map for lookup by ISBN, Set for unique authors, sorted List for display. */
public class BookCatalog {
    private final Repository<String, Book> books = new Repository<>(Book::isbn);

    public void add(Book book) {
        books.save(book);
    }

    public Set<String> authors() {
        Set<String> names = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (Book b : books.findAllSorted(Comparator.comparing(Book::isbn))) {
            names.add(b.author());
        }
        return names;
    }

    public List<Book> sortedByTitle() {
        return books.findAllSorted(Comparator.comparing(Book::title, String.CASE_INSENSITIVE_ORDER));
    }

    public int size() {
        return books.size();
    }
}
