import java.util.logging.Level;
import java.util.logging.Logger;

public class Main {
    private static final Logger LOG = Logger.getLogger(Main.class.getName());

    public static void main(String[] args) {
        BookCatalog catalog = new BookCatalog();
        add(catalog, "111", "Effective Java", "Joshua Bloch", "2018");
        add(catalog, "222", "Clean Code", "Robert C. Martin", "2008");
        add(catalog, "111", "Duplicate", "Someone", "2020");
        add(catalog, "333", "Bad Year", "Someone", "abc");

        catalog.sortedByTitle().forEach(System.out::println);
        System.out.println("Authors: " + catalog.authors());
    }

    /** Takes the year as text, like real user input, and never crashes on bad values. */
    static boolean add(BookCatalog catalog, String isbn, String title, String author, String year) {
        try {
            catalog.add(new Book(isbn, title, author, Integer.parseInt(year)));
            return true;
        } catch (IllegalArgumentException e) { // also covers NumberFormatException
            LOG.log(Level.WARNING, "Could not add ISBN {0}: {1}", new Object[]{isbn, e.getMessage()});
            return false;
        }
    }
}
