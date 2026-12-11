package com.example.d3t2.service;

import com.example.d3t2.exception.DuplicateResourceException;
import com.example.d3t2.exception.ResourceNotFoundException;
import com.example.d3t2.model.Book;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/** Keeps books in memory so this task can focus on error handling instead of a database. */
@Service
public class BookService {

    private static final Logger log = LoggerFactory.getLogger(BookService.class);

    private final Map<Long, Book> books = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public List<Book> findAll() {
        return new ArrayList<>(books.values());
    }

    public Book findById(Long id) {
        Book book = books.get(id);
        if (book == null) {
            throw new ResourceNotFoundException("Book with id " + id + " not found");
        }
        return book;
    }

    public Book create(Book book) {
        boolean exists = books.values().stream()
                .anyMatch(b -> b.getTitle().equalsIgnoreCase(book.getTitle())
                        && b.getAuthor().equalsIgnoreCase(book.getAuthor()));
        if (exists) {
            throw new DuplicateResourceException(
                    "Book '" + book.getTitle() + "' by " + book.getAuthor() + " already exists");
        }
        book.setId(nextId.getAndIncrement());
        books.put(book.getId(), book);
        log.debug("Created book {}", book.getId());
        return book;
    }

    public void delete(Long id) {
        if (books.remove(id) == null) {
            throw new ResourceNotFoundException("Book with id " + id + " not found");
        }
        log.debug("Deleted book {}", id);
    }

    /** Exists only so the generic 500 handler can be demonstrated and tested. */
    public void simulateCrash() {
        throw new IllegalStateException("Simulated internal failure with secret detail: db-password=1234");
    }
}
