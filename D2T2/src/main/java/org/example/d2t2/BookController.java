package org.example.d2t2;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.concurrent.atomic.AtomicInteger;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final List<Book> books = new ArrayList<>();
    private final AtomicInteger nextId = new AtomicInteger(1);

    // GET /api/books?author=Rowling&maxPrice=500
    @GetMapping
    public List<Book> getBooks(
            @RequestParam(required = false) String author,
            @RequestParam(required = false) Double maxPrice) {

        if (maxPrice != null && maxPrice <= 0) {
            throw new IllegalArgumentException("maxPrice must be greater than 0, but got: " + maxPrice);
        }

        List<Book> result = new ArrayList<>();
        for (Book b : books) {
            boolean authorOk = author == null || b.getAuthor().equalsIgnoreCase(author);
            boolean priceOk = maxPrice == null || b.getPrice() <= maxPrice;
            if (authorOk && priceOk) {
                result.add(b);
            }
        }
        return result;
    }

    // GET /api/books/1
    @GetMapping("/{id}")
    public Book getBook(@PathVariable int id) {
        for (Book b : books) {
            if (b.getId() == id) {
                return b;
            }
        }
        throw new NoSuchElementException("No book found with ID " + id);
    }

    // POST /api/books
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Book addBook(@Valid @RequestBody Book book) {
        book.setId(nextId.getAndIncrement());
        books.add(book);
        return book;
    }
}