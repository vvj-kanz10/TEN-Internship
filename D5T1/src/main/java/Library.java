import java.util.ArrayList;
import java.util.List;

/** Keeps the list of book titles. Bad input is rejected with a clear message. */
public class Library {
    static final int MAX_TITLE_LENGTH = 100;
    private final List<String> books = new ArrayList<>();

    public void addBook(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be empty");
        }
        String clean = title.strip();
        if (clean.length() > MAX_TITLE_LENGTH) {
            throw new IllegalArgumentException("Title is longer than " + MAX_TITLE_LENGTH + " characters");
        }
        if (books.stream().anyMatch(clean::equalsIgnoreCase)) {
            throw new IllegalArgumentException("Book already exists: " + clean);
        }
        books.add(clean);
    }

    public List<String> books() {
        return List.copyOf(books);
    }
}
