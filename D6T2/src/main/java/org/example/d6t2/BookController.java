package org.example.d6t2;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/books")
public class BookController {
    private final Map<Long, Book> books = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong();

    /** Example: GET /api/books?author=bloch&title=java&limit=5 */
    @GetMapping
    public List<Book> search(
            @RequestParam(defaultValue = "") @Size(max = 60) String author,
            @RequestParam(defaultValue = "") @Size(max = 100) String title,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int limit) {
        return books.values().stream()
                .filter(b -> contains(b.author(), author) && contains(b.title(), title))
                .sorted((a, b) -> Long.compare(a.id(), b.id()))
                .limit(limit)
                .toList();
    }

    @GetMapping("/{id}")
    public Book get(@PathVariable long id) {
        Book book = books.get(id);
        if (book == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No book with id " + id);
        }
        return book;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Book add(@Valid @RequestBody BookRequest request) {
        long id = nextId.incrementAndGet();
        Book book = new Book(id, request.title().strip(), request.author().strip(), request.year());
        books.put(id, book);
        return book;
    }

    private static boolean contains(String value, String search) {
        return value.toLowerCase().contains(search.strip().toLowerCase());
    }
}
