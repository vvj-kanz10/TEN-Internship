package com.delivery;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Custom JPQL queries. Parameters are always bound, never joined into the query text. */
public interface OrderRepository extends JpaRepository<FoodOrder, Long> {

    @Query("select o from FoodOrder o join fetch o.customer where o.code = :code")
    Optional<FoodOrder> findByCode(@Param("code") String code);

    @Query(value = "select o from FoodOrder o join fetch o.customer where o.status = :status",
           countQuery = "select count(o) from FoodOrder o where o.status = :status")
    Page<FoodOrder> findByStatus(@Param("status") Status status, Pageable page);

    @Query("""
            select new com.delivery.StatusTotal(o.status, count(o), sum(o.amount))
            from FoodOrder o group by o.status order by o.status""")
    List<StatusTotal> totalsByStatus();

    @Query("""
            select new com.delivery.CustomerTotal(c.name, sum(o.amount))
            from FoodOrder o join o.customer c
            where o.status <> com.delivery.Status.CANCELLED
            group by c.id, c.name order by sum(o.amount) desc, c.name""")
    List<CustomerTotal> topCustomers(Pageable page);
}
