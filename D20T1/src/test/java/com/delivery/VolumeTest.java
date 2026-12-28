package com.delivery;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/** One check against a real in-memory database at today's size. */
@SpringBootTest(properties = {"delivery.seed.count=40000", "delivery.demo=true"})
class VolumeTest {
    @Autowired OrderRepository orders;

    @Test void handlesFortyThousandOrders() {
        assertEquals(40_000, orders.count());
    }
}
