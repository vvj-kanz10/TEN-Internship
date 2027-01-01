package com.attendance;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "attendance.demo", havingValue = "true")
public class DemoRunner implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(DemoRunner.class);
    private final Seeder seeder;
    private final AttendanceService service;
    private final int count;

    public DemoRunner(Seeder seeder, AttendanceService service, @Value("${attendance.seed.count}") int count) {
        this.seeder = seeder;
        this.service = service;
        this.count = count;
    }

    @Override
    public void run(String... args) {
        long t0 = System.nanoTime();
        seeder.seed(count);
        time("Save all records", t0);
        long t1 = System.nanoTime();
        var summary = service.summary("S0001");
        time("One student summary", t1);
        log.info("S0001: {}", summary);
    }

    private void time(String step, long start) {
        log.info("TIMING {} : {} ms", step, (System.nanoTime() - start) / 1_000_000);
    }
}
