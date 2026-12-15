package org.example.d7t2;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** In-memory store. Methods are synchronized so parallel requests cannot break the rules. */
@Service
public class LibraryService {
    private static final Logger LOG = LoggerFactory.getLogger(LibraryService.class);

    private final Map<Long, Book> books = new LinkedHashMap<>();
    private final LibraryProperties settings;
    private long nextId = 1;

    public LibraryService(LibraryProperties settings) {
        this.settings = settings;
    }

    public synchronized Book add(String title, String author) {
        if (books.size() >= settings.maxBooks()) {
            throw new ConflictException("The library is full");
        }
        String t = title.trim();
        String a = author.trim();
        boolean exists = books.values().stream()
                .anyMatch(b -> b.title().equalsIgnoreCase(t) && b.author().equalsIgnoreCase(a));
        if (exists) {
            throw new ConflictException("This book is already in the library");
        }
        Book book = new Book(nextId++, t, a, null);
        books.put(book.id(), book);
        LOG.info("Added book {}", book.id());
        return book;
    }

    public synchronized List<Book> all() {
        return new ArrayList<>(books.values());
    }

    public synchronized Book get(long id) {
        Book book = books.get(id);
        if (book == null) {
            throw new NotFoundException("Book " + id + " not found");
        }
        return book;
    }

    public synchronized Book borrow(long id, String member) {
        Book book = get(id);
        if (book.borrowedBy() != null) {
            throw new ConflictException("Book " + id + " is already borrowed");
        }
        String name = member.trim();
        long held = books.values().stream().filter(b -> name.equalsIgnoreCase(b.borrowedBy())).count();
        if (held >= settings.maxLoansPerMember()) {
            throw new ConflictException("Borrow limit reached for this member");
        }
        return save(new Book(id, book.title(), book.author(), name));
    }

    public synchronized Book giveBack(long id) {
        Book book = get(id);
        if (book.borrowedBy() == null) {
            throw new ConflictException("Book " + id + " is not borrowed");
        }
        return save(new Book(id, book.title(), book.author(), null));
    }

    private Book save(Book book) {
        books.put(book.id(), book);
        return book;
    }
}
