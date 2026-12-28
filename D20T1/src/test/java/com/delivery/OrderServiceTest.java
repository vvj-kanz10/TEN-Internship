package com.delivery;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessResourceFailureException;

/** No real database here: every repository answer is mocked. */
@ExtendWith(MockitoExtension.class)
class OrderServiceTest {
    @Mock OrderRepository orders;
    @InjectMocks OrderService service;

    private static FoodOrder order() {
        return new FoodOrder("A-1", "Asha", new BigDecimal("250"));
    }

    @Test void placeSavesATrimmedPlacedOrder() {
        when(orders.existsById("A-1")).thenReturn(false);
        when(orders.save(any())).thenAnswer(call -> call.getArgument(0));
        service.place("A-1", "  Asha ", new BigDecimal("250"));
        ArgumentCaptor<FoodOrder> saved = ArgumentCaptor.forClass(FoodOrder.class);
        verify(orders).save(saved.capture());
        assertEquals("Asha", saved.getValue().getCustomer());
        assertEquals(Status.PLACED, saved.getValue().getStatus());
    }

    @Test void duplicateIdIsNotSaved() {
        when(orders.existsById("A-1")).thenReturn(true);
        assertThrows(IllegalStateException.class, () -> service.place("A-1", "Asha", BigDecimal.TEN));
        verify(orders, never()).save(any());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", "1000000", "1.005"})
    void badAmountNeverReachesTheDatabase(String amount) {
        assertThrows(IllegalArgumentException.class, () -> service.place("A-1", "Asha", new BigDecimal(amount)));
        verifyNoInteractions(orders);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "bad id!", "1234567890123456789012345678901"})
    void badIdNeverReachesTheDatabase(String id) {
        assertThrows(IllegalArgumentException.class, () -> service.place(id, "Asha", BigDecimal.TEN));
        verifyNoInteractions(orders);
    }

    @Test void nullsAreRefused() {
        assertThrows(IllegalArgumentException.class, () -> service.place(null, "Asha", BigDecimal.TEN));
        assertThrows(IllegalArgumentException.class, () -> service.place("A-1", null, BigDecimal.TEN));
        assertThrows(IllegalArgumentException.class, () -> service.place("A-1", "Asha", null));
        verifyNoInteractions(orders);
    }

    @Test void allowedMoveIsSaved() {
        FoodOrder order = order();
        when(orders.findById("A-1")).thenReturn(Optional.of(order));
        when(orders.save(order)).thenReturn(order);
        assertEquals(Status.PREPARING, service.move("A-1", Status.PREPARING).getStatus());
        verify(orders).save(order);
    }

    @Test void blockedMoveIsNotSaved() {
        when(orders.findById("A-1")).thenReturn(Optional.of(order()));
        assertThrows(IllegalStateException.class, () -> service.move("A-1", Status.DELIVERED));
        verify(orders, never()).save(any());
    }

    @Test void missingOrderThrows() {
        when(orders.findById("X")).thenReturn(Optional.empty());
        assertThrows(NoSuchElementException.class, () -> service.get("X"));
    }

    @Test void totalComesFromTheRepository() {
        when(orders.totalSpent("Asha")).thenReturn(new BigDecimal("500"));
        assertEquals(new BigDecimal("500"), service.totalSpent(" Asha "));
    }

    @Test void databaseFailureIsNotHidden() {
        when(orders.findById("A-1")).thenThrow(new DataAccessResourceFailureException("db down"));
        assertThrows(DataAccessResourceFailureException.class, () -> service.get("A-1"));
    }
}
