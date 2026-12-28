package com.delivery;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest(properties = "delivery.demo=false")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class RepositoryTest {
    @Autowired OrderService service;
    @Autowired OrderRepository orders;

    @BeforeAll void seed() {
        service.seed(35_000);
    }

    @Test void savesThirtyFiveThousandOrders() {
        assertEquals(35_000, orders.count());
        assertEquals(35_000, service.totals().stream().mapToLong(StatusTotal::orders).sum());
    }

    @Test void findsByCodeWithCustomer() {
        assertEquals("Customer 1", service.get("ORD-0000001").getCustomer().getName());
    }

    @Test void pagesByStatus() {
        var page = service.byStatus(Status.PLACED, 0, 20);
        assertEquals(20, page.getContent().size());
        assertEquals(7_000, page.getTotalElements());
        assertTrue(service.byStatus(Status.PLACED, 100_000, 20).isEmpty());
    }

    @Test void topCustomersAreInOrder() {
        var top = service.topCustomers(10);
        assertEquals(10, top.size());
        for (int i = 1; i < top.size(); i++)
            assertTrue(top.get(i - 1).spent().compareTo(top.get(i).spent()) >= 0);
    }

    @Test @Transactional void moveIsSavedAndBadMoveIsRefused() {
        service.move("ORD-0000005", Status.PREPARING);   // 5 % 5 = PLACED
        assertEquals(Status.PREPARING, service.get("ORD-0000005").getStatus());
        assertThrows(IllegalStateException.class, () -> service.move("ORD-0000005", Status.DELIVERED));
    }

    @Test void badInputIsRefused() {
        assertThrows(NoSuchElementException.class, () -> service.get("' or 1=1 --"));
        assertThrows(IllegalArgumentException.class, () -> service.byStatus(Status.PLACED, -1, 20));
        assertThrows(IllegalArgumentException.class, () -> service.byStatus(Status.PLACED, 0, 101));
        assertThrows(IllegalArgumentException.class, () -> service.topCustomers(0));
        assertThrows(IllegalArgumentException.class, () -> service.seed(0));
        assertThrows(IllegalArgumentException.class,
                () -> new FoodOrder("X-1", new Customer("A"), BigDecimal.ZERO, Status.PLACED));
        assertThrows(IllegalArgumentException.class, () -> new Customer(" "));
    }
}
