import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Main {
    private static final Logger LOG = Logger.getLogger(Main.class.getName());

    public static void main(String[] args) {
        Library library = new Library();
        System.out.println("Library Management System - setup check");

        // The last two entries are deliberately bad, to show the program keeps running.
        for (String title : List.of("Clean Code", "Effective Java", "", "clean code")) {
            tryAdd(library, title);
        }
        System.out.println("Books in library: " + library.books());
    }

    static boolean tryAdd(Library library, String title) {
        try {
            library.addBook(title);
            System.out.println("Added: " + title);
            return true;
        } catch (IllegalArgumentException e) {
            LOG.log(Level.WARNING, "Could not add book ''{0}'': {1}", new Object[]{title, e.getMessage()});
            return false;
        }
    }
}
