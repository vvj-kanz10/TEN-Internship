package org.example.d8t2;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
public class LibraryController {
    private final LibraryService service;

    public LibraryController(LibraryService service) {
        this.service = service;
    }

    public record BookRequest(@NotBlank @Size(max = 20) String isbn,
                              @NotBlank @Size(max = 150) String title,
                              @NotBlank @Size(max = 100) String author,
                              @Min(1) @Max(1000) int copies) {
    }

    // Returned instead of the entity, so lazy fields are never serialised.
    public record LoanView(Long id, Long bookId, String title, String memberName,
                           LocalDate dueDate, LocalDate returnedOn) {
        static LoanView of(Loan l) {
            return new LoanView(l.getId(), l.getBook().getId(), l.getBook().getTitle(),
                    l.getMemberName(), l.getDueDate(), l.getReturnedOn());
        }
    }

    @PostMapping("/books")
    @ResponseStatus(HttpStatus.CREATED)
    public Book add(@Valid @RequestBody BookRequest r) {
        return service.addBook(r.isbn(), r.title(), r.author(), r.copies());
    }

    @GetMapping("/books/{id}")
    public Book get(@PathVariable Long id) {
        return service.get(id);
    }

    @GetMapping("/books/search")
    public List<Book> search(@RequestParam @NotBlank String q) {
        return service.search(q);
    }

    @GetMapping("/books/available")
    public List<Book> available() {
        return service.available();
    }

    // The borrower is the logged-in user, so nobody can borrow in another person's name.
    @PostMapping("/books/{id}/loans")
    @ResponseStatus(HttpStatus.CREATED)
    public LoanView borrow(@PathVariable Long id, Authentication auth) {
        return LoanView.of(service.borrow(id, auth.getName()));
    }

    @PostMapping("/loans/{id}/return")
    public LoanView giveBack(@PathVariable Long id, Authentication auth) {
        boolean librarian = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_LIBRARIAN"));
        return LoanView.of(service.giveBack(id, auth.getName(), librarian));
    }

    @GetMapping("/loans/overdue")
    public List<LoanView> overdue() {
        return service.overdue().stream().map(LoanView::of).toList();
    }
}
