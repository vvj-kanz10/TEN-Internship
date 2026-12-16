package org.example.d8t1;

import jakarta.persistence.*;

import java.time.LocalDate;

/** One member borrowing one copy of a book. Many loans can point to one book. */
@Entity
@Table(name = "loans")
public class Loan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id")
    private Book book;

    @Column(nullable = false, length = 100)
    private String memberName;

    @Column(nullable = false)
    private LocalDate dueDate;

    private LocalDate returnedOn;

    protected Loan() {
    }

    public Loan(Book book, String memberName, LocalDate dueDate) {
        this.book = book;
        this.memberName = memberName;
        this.dueDate = dueDate;
    }

    public void markReturned(LocalDate date) { this.returnedOn = date; }

    public Long getId() { return id; }
    public Book getBook() { return book; }
    public String getMemberName() { return memberName; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnedOn() { return returnedOn; }
}
