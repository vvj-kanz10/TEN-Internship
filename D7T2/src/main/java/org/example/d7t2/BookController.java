package org.example.d7t2;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/books")
public class BookController {
    private final LibraryService service;

    public BookController(LibraryService service) {
        this.service = service;
    }

    public record BookRequest(@NotBlank(message = "title is required") @Size(max = 150) String title,
                              @NotBlank(message = "author is required") @Size(max = 100) String author) {
    }

    public record BorrowRequest(@NotBlank(message = "memberName is required") @Size(max = 100) String memberName) {
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Book add(@Valid @RequestBody BookRequest r) {
        return service.add(r.title(), r.author());
    }

    @GetMapping
    public List<Book> all() {
        return service.all();
    }

    @GetMapping("/{id}")
    public Book get(@PathVariable long id) {
        return service.get(id);
    }

    @PostMapping("/{id}/borrow")
    public Book borrow(@PathVariable long id, @Valid @RequestBody BorrowRequest r) {
        return service.borrow(id, r.memberName());
    }

    @PostMapping("/{id}/return")
    public Book giveBack(@PathVariable long id) {
        return service.giveBack(id);
    }
}
