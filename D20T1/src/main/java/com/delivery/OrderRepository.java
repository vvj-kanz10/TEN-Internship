package com.delivery;

import java.math.BigDecimal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrderRepository extends JpaRepository<FoodOrder, String> {
    @Query("""
            select coalesce(sum(o.amount), 0) from FoodOrder o
            where o.customer = :customer and o.status <> com.delivery.Status.CANCELLED""")
    BigDecimal totalSpent(@Param("customer") String customer);
}
