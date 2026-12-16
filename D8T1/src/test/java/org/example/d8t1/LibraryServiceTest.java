package org.example.d8t1;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Unit tests: both repositories are mocks, so no database or Spring server starts. */
@ExtendWith(MockitoExtension.class)
class LibraryServiceTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 1, 15);
    private final Clock clock = Clock.fixed(Instant.parse("2026-01-15T10:00:00Z"), ZoneOffset.UTC);

    @Mock BookRepository books;
    @Mock LoanRepository loans;

    private LibraryService service;

    @BeforeEach
    void setUp() {
        service = new LibraryService(books, loans, 14, clock);
    }

    private static Book book(int copies) {
        return new Book("111", "Effective Java", "Joshua Bloch", copies);
    }

    private static void assertStatus(Runnable call, HttpStatus status) {
        assertThatThrownBy(call::run)
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        e -> assertThat(e.getStatusCode()).isEqualTo(status));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void loanDaysBelowOneIsRejected(int days) {
        assertThatThrownBy(() -> new LibraryService(books, loans, days, clock))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Nested
    class AddBook {
        @Test
        void savesTrimmedValues() {
            when(books.save(any(Book.class))).thenAnswer(i -> i.getArgument(0));

            Book saved = service.addBook(" 111 ", " Effective Java ", " Joshua Bloch ", 2);

            assertThat(saved.getIsbn()).isEqualTo("111");
            assertThat(saved.getTitle()).isEqualTo("Effective Java");
            assertThat(saved.getAuthor()).isEqualTo("Joshua Bloch");
            assertThat(saved.getTotalCopies()).isEqualTo(2);
            verify(books).existsByIsbn("111");
        }

        @Test
        void duplicateIsbnIsConflictAndNothingIsSaved() {
            when(books.existsByIsbn("111")).thenReturn(true);

            assertStatus(() -> service.addBook("111", "T", "A", 1), HttpStatus.CONFLICT);

            verify(books, never()).save(any());
        }
    }

    @Nested
    class Reading {
        @Test
        void getReturnsTheBook() {
            Book book = book(1);
            when(books.findById(1L)).thenReturn(Optional.of(book));

            assertThat(service.get(1L)).isSameAs(book);
        }

        @Test
        void missingBookIsNotFound() {
            when(books.findById(9L)).thenReturn(Optional.empty());

            assertStatus(() -> service.get(9L), HttpStatus.NOT_FOUND);
        }

        @Test
        void searchTrimsTheText() {
            when(books.search("java")).thenReturn(List.of(book(1)));

            assertThat(service.search("  java ")).hasSize(1);
        }

        @Test
        void availableCanBeEmpty() {
            when(books.findAvailable()).thenReturn(List.of());

            assertThat(service.available()).isEmpty();
        }

        @Test
        void overdueAsksForLoansBeforeToday() {
            when(loans.findOverdue(TODAY)).thenReturn(List.of());

            assertThat(service.overdue()).isEmpty();
            verify(loans).findOverdue(TODAY);
        }
    }

    @Nested
    class Borrow {
        @Test
        void lastCopyCanBeBorrowedAndIsDueIn14Days() {
            when(books.findForUpdate(1L)).thenReturn(Optional.of(book(2)));
            when(loans.countActive(1L)).thenReturn(1L);
            when(loans.save(any(Loan.class))).thenAnswer(i -> i.getArgument(0));

            Loan loan = service.borrow(1L, " Anu ");

            assertThat(loan.getMemberName()).isEqualTo("Anu");
            assertThat(loan.getDueDate()).isEqualTo(TODAY.plusDays(14));
            assertThat(loan.getReturnedOn()).isNull();
        }

        @Test
        void noCopiesLeftIsConflict() {
            when(books.findForUpdate(1L)).thenReturn(Optional.of(book(2)));
            when(loans.countActive(1L)).thenReturn(2L);

            assertStatus(() -> service.borrow(1L, "Anu"), HttpStatus.CONFLICT);

            verify(loans, never()).save(any());
        }

        @Test
        void missingBookIsNotFound() {
            when(books.findForUpdate(9L)).thenReturn(Optional.empty());

            assertStatus(() -> service.borrow(9L, "Anu"), HttpStatus.NOT_FOUND);

            verifyNoInteractions(loans);
        }

        @Test
        void databaseFailureIsNotHidden() {
            when(books.findForUpdate(1L)).thenThrow(new IllegalStateException("DB down"));

            assertThatThrownBy(() -> service.borrow(1L, "Anu")).hasMessage("DB down");
        }
    }

    @Nested
    class GiveBack {
        @Test
        void marksTheLoanReturnedToday() {
            Loan loan = new Loan(book(1), "Anu", TODAY.plusDays(3));
            when(loans.findById(5L)).thenReturn(Optional.of(loan));

            assertThat(service.giveBack(5L).getReturnedOn()).isEqualTo(TODAY);
        }

        @Test
        void secondReturnIsConflictAndKeepsTheFirstDate() {
            Loan loan = new Loan(book(1), "Anu", TODAY);
            loan.markReturned(TODAY.minusDays(2));
            when(loans.findById(5L)).thenReturn(Optional.of(loan));

            assertStatus(() -> service.giveBack(5L), HttpStatus.CONFLICT);

            assertThat(loan.getReturnedOn()).isEqualTo(TODAY.minusDays(2));
        }

        @Test
        void missingLoanIsNotFound() {
            when(loans.findById(9L)).thenReturn(Optional.empty());

            assertStatus(() -> service.giveBack(9L), HttpStatus.NOT_FOUND);
        }
    }
}
