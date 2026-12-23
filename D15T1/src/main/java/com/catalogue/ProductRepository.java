package com.catalogue;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @Query("SELECT p FROM Product p JOIN FETCH p.category WHERE p.sku = :sku")
    Optional<Product> findBySku(@Param("sku") String sku);

    @Query(value = "SELECT p FROM Product p JOIN FETCH p.category c WHERE c.name = :category",
           countQuery = "SELECT COUNT(p) FROM Product p WHERE p.category.name = :category")
    Page<Product> findByCategory(@Param("category") String category, Pageable page);

    @Query("SELECT p FROM Product p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :text, '%')) ESCAPE '!'")
    Page<Product> searchByName(@Param("text") String text, Pageable page);

    @Query("SELECT p FROM Product p WHERE p.price BETWEEN :min AND :max")
    Page<Product> findInPriceRange(@Param("min") BigDecimal min, @Param("max") BigDecimal max, Pageable page);

    @Query("""
            SELECT new com.catalogue.CategoryStats(c.name, COUNT(p), SUM(p.stock), AVG(p.price))
            FROM Product p JOIN p.category c
            GROUP BY c.name
            ORDER BY c.name""")
    List<CategoryStats> statsPerCategory();

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Product p SET p.stock = p.stock + :amount WHERE p.stock < :threshold")
    int restock(@Param("threshold") int threshold, @Param("amount") int amount);
}
