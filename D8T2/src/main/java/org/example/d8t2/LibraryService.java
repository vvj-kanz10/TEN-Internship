package org.example.d8t2;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class LibraryService {
    private final BookRepository books;
    private final LoanRepository loans;
    private final int loanDays;
    private final Clock clock;

    public LibraryService(BookRepository books, LoanRepository loans,
                          @Value("${library.loan-days}") int loanDays,
                          Clock clock) {
        if (loanDays < 1) {
            throw new IllegalArgumentException("LOAN_DAYS must be at least 1");
        }
        this.books = books;
        this.loans = loans;
        this.loanDays = loanDays;
        this.clock = clock;
    }

    public Book addBook(String isbn, String title, String author, int copies) {
        String cleanIsbn = isbn.trim();
        if (books.existsByIsbn(cleanIsbn)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A book with this ISBN already exists");
        }
        return books.save(new Book(cleanIsbn, title.trim(), author.trim(), copies));
    }

    @Transactional(readOnly = true)
    public Book get(Long id) {
        return books.findById(id).orElseThrow(() -> notFound("Book not found"));
    }

    @Transactional(readOnly = true)
    public List<Book> search(String text) {
        return books.search(text.trim());
    }

    @Transactional(readOnly = true)
    public List<Book> available() {
        return books.findAvailable();
    }

    public Loan borrow(Long bookId, String member) {
        Book book = books.findForUpdate(bookId).orElseThrow(() -> notFound("Book not found"));
        if (loans.countActive(bookId) >= book.getTotalCopies()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No copies available");
        }
        return loans.save(new Loan(book, member.trim(), LocalDate.now(clock).plusDays(loanDays)));
    }

    public Loan giveBack(Long loanId, String username, boolean librarian) {
        Loan loan = loans.findById(loanId).orElseThrow(() -> notFound("Loan not found"));
        if (!librarian && !loan.getMemberName().equals(username)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This is not your loan");
        }
        if (loan.getReturnedOn() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Already returned");
        }
        loan.markReturned(LocalDate.now(clock));
        loan.getBook().getTitle(); // load the lazy book while the transaction is open
        return loan;
    }

    @Transactional(readOnly = true)
    public List<Loan> overdue() {
        return loans.findOverdue(LocalDate.now(clock));
    }

    private static ResponseStatusException notFound(String message) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, message);
    }
}
