package org.example.d7t1;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long> {

    boolean existsByIsbn(String isbn);

    // Locks the row while borrowing, so two people cannot take the last copy together.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from Book b where b.id = :id")
    Optional<Book> findForUpdate(@Param("id") Long id);

    // locate() treats % and _ as normal characters, unlike LIKE.
    @Query("""
            select b from Book b
            where locate(lower(:text), lower(b.title)) > 0
               or locate(lower(:text), lower(b.author)) > 0
            order by b.title
            """)
    List<Book> search(@Param("text") String text);

    @Query("""
            select b from Book b
            where b.totalCopies > (select count(l) from Loan l where l.book = b and l.returnedOn is null)
            order by b.title
            """)
    List<Book> findAvailable();
}
