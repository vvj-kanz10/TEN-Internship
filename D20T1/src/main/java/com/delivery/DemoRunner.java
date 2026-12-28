package com.delivery;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "delivery.demo", havingValue = "true")
public class DemoRunner implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(DemoRunner.class);
    private final OrderService service;
    private final OrderRepository orders;
    private final int count;

    public DemoRunner(OrderService service, OrderRepository orders, @Value("${delivery.seed.count}") int count) {
        this.service = service;
        this.orders = orders;
        this.count = count;
    }

    @Override
    public void run(String... args) {
        if (count < 1 || count > 1_000_000)
            throw new IllegalArgumentException("delivery.seed.count must be 1 to 1000000");
        time("Save " + count + " orders", () -> {
            List<FoodOrder> batch = new ArrayList<>(count);
            for (int i = 1; i <= count; i++)
                batch.add(new FoodOrder(String.format("ORD-%07d", i), "Customer " + (i % 500),
                        BigDecimal.valueOf(100 + (i * 37) % 900)));
            orders.saveAll(batch);
            return orders.count();
        });
        time("Get one order", () -> service.get("ORD-0000001").getStatus());
        time("Move 1000 orders", () -> {
            for (int i = 1; i <= Math.min(count, 1000); i++)
                service.move(String.format("ORD-%07d", i), Status.PREPARING);
            return "done";
        });
        time("Total spent by one customer", () -> service.totalSpent("Customer 7"));
    }

    private void time(String step, Supplier<Object> work) {
        long start = System.nanoTime();
        Object result = work.get();
        log.info("TIMING {} : {} ms ({})", step, (System.nanoTime() - start) / 1_000_000, result);
    }
}
