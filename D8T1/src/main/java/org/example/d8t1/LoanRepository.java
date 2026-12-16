package org.example.d8t1;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface LoanRepository extends JpaRepository<Loan, Long> {

    @Query("select count(l) from Loan l where l.book.id = :bookId and l.returnedOn is null")
    long countActive(@Param("bookId") Long bookId);

    // join fetch loads the book in the same query.
    @Query("""
            select l from Loan l join fetch l.book
            where l.returnedOn is null and l.dueDate < :today
            order by l.dueDate
            """)
    List<Loan> findOverdue(@Param("today") LocalDate today);
}
