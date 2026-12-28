package com.delivery;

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
    private final int count;

    public DemoRunner(OrderService service, @Value("${delivery.seed.count}") int count) {
        this.service = service;
        this.count = count;
    }

    @Override
    public void run(String... args) {
        time("Save " + count + " orders", () -> { service.seed(count); return "done"; });
        time("Find one by code", () -> service.get("ORD-0000001").getStatus());
        time("Page of PLACED orders", () -> service.byStatus(Status.PLACED, 0, 20).getTotalElements() + " matches");
        time("Totals by status", () -> service.totals().size() + " rows");
        time("Top 10 customers", () -> service.topCustomers(10).size() + " rows");
    }

    private void time(String step, Supplier<Object> work) {
        long start = System.nanoTime();
        Object result = work.get();
        log.info("TIMING {} : {} ms ({})", step, (System.nanoTime() - start) / 1_000_000, result);
    }
}
