package com.attendance;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "attendance.demo=false")
class VolumeTest {
    @Autowired Seeder seeder;
    @Autowired AttendanceRepository attendance;
    @Autowired AttendanceService service;

    @Test
    void handlesSixtyThousandRecords() {
        seeder.seed(60_000);
        assertEquals(60_000, attendance.count());
        assertEquals(100, service.summary("S0600").total());
    }
}
