package com.delivery;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class OrderService {
    private final OrderRepository orders;
    private final CustomerRepository customers;

    public OrderService(OrderRepository orders, CustomerRepository customers) {
        this.orders = orders;
        this.customers = customers;
    }

    /** Adds orders shared between up to 500 customers. All or nothing. */
    @Transactional
    public void seed(int count) {
        if (count < 1 || count > 1_000_000)
            throw new IllegalArgumentException("delivery.seed.count must be 1 to 1000000");
        List<Customer> people = new ArrayList<>();
        for (int i = 0; i < Math.min(count, 500); i++) people.add(new Customer("Customer " + i));
        customers.saveAll(people);
        Status[] statuses = Status.values();
        List<FoodOrder> batch = new ArrayList<>(count);
        for (int i = 1; i <= count; i++) {
            batch.add(new FoodOrder(String.format("ORD-%07d", i), people.get(i % people.size()),
                    BigDecimal.valueOf(100 + (i * 37) % 900), statuses[i % statuses.length]));
        }
        orders.saveAll(batch);
    }

    public FoodOrder get(String code) {
        return orders.findByCode(code).orElseThrow(() -> new NoSuchElementException("No such order: " + code));
    }

    public Page<FoodOrder> byStatus(Status status, int page, int size) {
        if (status == null || page < 0 || size < 1 || size > 100)
            throw new IllegalArgumentException("Need a status, page >= 0 and size 1 to 100");
        return orders.findByStatus(status, PageRequest.of(page, size, Sort.by("code")));
    }

    public List<StatusTotal> totals() {
        return orders.totalsByStatus();
    }

    public List<CustomerTotal> topCustomers(int n) {
        if (n < 1 || n > 100) throw new IllegalArgumentException("n must be 1 to 100");
        return orders.topCustomers(PageRequest.of(0, n));
    }

    @Transactional
    public void move(String code, Status next) {
        get(code).moveTo(next);
    }
}
