package com.hospital.service;

import com.hospital.exception.BookingException;
import com.hospital.exception.ResourceNotFoundException;
import com.hospital.model.Appointment;
import com.hospital.model.AppointmentStatus;
import com.hospital.repository.AppointmentDbRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceMockitoTest {
    @Mock
    private AppointmentDbRepository repository;
    @Mock
    private NotificationGateway notifications;
    @Captor
    private ArgumentCaptor<Appointment> appointmentCaptor;

    private Clock fixedClock;
    private AppointmentService service;
    private LocalDateTime validFutureSlot;

    @BeforeEach
    void setUp() {
        fixedClock = Clock.fixed(Instant.parse("2026-12-20T09:00:00Z"), ZoneOffset.UTC);
        service = new AppointmentService(repository, notifications, fixedClock, 2);
        validFutureSlot = LocalDateTime.of(2026, 12, 21, 10, 30);
    }

    @Test
    @DisplayName("Books appointment, persists entity, and notifies patient in order")
    void booksAppointmentSuccessfully() {
        when(repository.existsPatientById("P-1")).thenReturn(true);
        when(repository.existsDoctorById("D-1")).thenReturn(true);
        when(repository.isDoctorSlotBooked("D-1", validFutureSlot)).thenReturn(false);
        when(repository.countActiveForDoctorOnDate("D-1", validFutureSlot.toLocalDate())).thenReturn(1L);
        when(repository.save(any(Appointment.class))).thenAnswer(inv -> inv.getArgument(0));

        Appointment result = service.bookAppointment("P-1", "D-1", validFutureSlot);

        assertNotNull(result.getId());
        assertEquals(AppointmentStatus.SCHEDULED, result.getStatus());

        verify(repository).save(appointmentCaptor.capture());
        assertEquals("P-1", appointmentCaptor.getValue().getPatientId());

        InOrder order = inOrder(repository, notifications);
        order.verify(repository).save(any(Appointment.class));
        order.verify(notifications).sendBookingConfirmation("P-1", result.getId());
    }

    @Test
    void throwsWhenPatientMissingAndNeverSaves() {
        when(repository.existsPatientById("P-99")).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () ->
                service.bookAppointment("P-99", "D-1", validFutureSlot));

        verify(repository, never()).save(any());
        verifyNoInteractions(notifications);
    }

    @Test
    void throwsWhenDoctorMissing() {
        when(repository.existsPatientById("P-1")).thenReturn(true);
        when(repository.existsDoctorById("D-99")).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () ->
                service.bookAppointment("P-1", "D-99", validFutureSlot));

        verify(repository, never()).save(any());
    }

    @Test
    void rejectsDoubleBookingAndDailyCapExceeded() {
        when(repository.existsPatientById("P-1")).thenReturn(true);
        when(repository.existsDoctorById("D-1")).thenReturn(true);
        when(repository.isDoctorSlotBooked("D-1", validFutureSlot)).thenReturn(true);

        assertThrows(BookingException.class, () ->
                service.bookAppointment("P-1", "D-1", validFutureSlot));

        when(repository.isDoctorSlotBooked("D-1", validFutureSlot)).thenReturn(false);
        when(repository.countActiveForDoctorOnDate("D-1", validFutureSlot.toLocalDate())).thenReturn(2L);

        assertThrows(BookingException.class, () ->
                service.bookAppointment("P-1", "D-1", validFutureSlot));

        verify(repository, never()).save(any());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void rejectsBlankPatientIds(String invalidPatientId) {
        assertThrows(IllegalArgumentException.class, () ->
                service.bookAppointment(invalidPatientId, "D-1", validFutureSlot));
        verifyNoInteractions(repository, notifications);
    }

    @Test
    void rejectsPastAppointmentWithoutQueryingDb() {
        LocalDateTime past = LocalDateTime.of(2026, 12, 19, 10, 0);
        assertThrows(BookingException.class, () ->
                service.bookAppointment("P-1", "D-1", past));
        verifyNoInteractions(repository, notifications);
    }

    @Test
    void cancelsScheduledAppointmentAndRejectsCompletedOrAlreadyCancelled() {
        Appointment scheduled = new Appointment("A-1", "P-1", "D-1", validFutureSlot, AppointmentStatus.SCHEDULED);
        when(repository.findById("A-1")).thenReturn(Optional.of(scheduled));
        when(repository.save(any(Appointment.class))).thenAnswer(inv -> inv.getArgument(0));

        Appointment cancelled = service.cancelAppointment("A-1");
        assertEquals(AppointmentStatus.CANCELLED, cancelled.getStatus());
        verify(notifications).sendCancellationNotice("P-1", "A-1");

        Appointment completed = new Appointment("A-2", "P-1", "D-1", validFutureSlot, AppointmentStatus.COMPLETED);
        when(repository.findById("A-2")).thenReturn(Optional.of(completed));
        assertThrows(BookingException.class, () -> service.cancelAppointment("A-2"));
    }

    @Test
    void propagatesDatabaseFailureWithoutSendingNotification() {
        when(repository.existsPatientById("P-1")).thenReturn(true);
        when(repository.existsDoctorById("D-1")).thenReturn(true);
        when(repository.save(any())).thenThrow(new RuntimeException("DB unavailable"));

        assertThrows(RuntimeException.class, () ->
                service.bookAppointment("P-1", "D-1", validFutureSlot));

        verifyNoInteractions(notifications);
    }

    @Test
    void returnsPatientAppointments() {
        Appointment appt = new Appointment("A-1", "P-1", "D-1", validFutureSlot, AppointmentStatus.SCHEDULED);
        when(repository.findByPatientId("P-1")).thenReturn(List.of(appt));

        assertEquals(1, service.getPatientAppointments("P-1").size());
    }
}
