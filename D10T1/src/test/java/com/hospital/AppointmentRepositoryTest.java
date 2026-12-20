package com.hospital;

import com.hospital.config.AppConfig;
import com.hospital.exception.DuplicateEntityException;
import com.hospital.exception.EntityNotFoundException;
import com.hospital.exception.SlotConflictException;
import com.hospital.model.Appointment;
import com.hospital.model.AppointmentStatus;
import com.hospital.repository.AppointmentRepository;
import com.hospital.service.BookingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AppointmentRepositoryTest {
    private AppointmentRepository repository;
    private BookingService service;
    private LocalDateTime tomorrow9am;

    @BeforeEach
    void setUp() {
        repository = new AppointmentRepository();
        AppConfig config = new AppConfig("Test", "test", ZoneId.of("UTC"), 2, 30);
        service = new BookingService(repository, config);
        tomorrow9am = LocalDateTime.now(ZoneId.of("UTC")).plusDays(1).withHour(9).withMinute(0).withSecond(0).withNano(0);
    }

    @Test
    void savesAndReturnsSortedByScheduledTime() {
        service.schedule("APT-2", "P1", "Alice", "D1", "Cardiology", tomorrow9am.plusHours(2), "Checkup");
        service.schedule("APT-1", "P2", "Bob", "D2", "Pediatrics", tomorrow9am, "Fever");

        List<Appointment> all = repository.findAllSorted();
        assertEquals(2, all.size());
        assertEquals("APT-1", all.get(0).getId());
        assertEquals("APT-2", all.get(1).getId());
        assertEquals(2, repository.listDepartments().size());
    }

    @Test
    void rejectsDuplicateIdAndSlotConflict() {
        service.schedule("APT-1", "P1", "Alice", "D1", "Cardiology", tomorrow9am, "Consult");

        assertThrows(SlotConflictException.class, () ->
                service.schedule("APT-2", "P2", "Bob", "D1", "Cardiology", tomorrow9am, "Double booking"));

        assertThrows(DuplicateEntityException.class, () ->
                service.schedule("APT-1", "P3", "Carol", "D2", "ENT", tomorrow9am.plusHours(1), "Dup ID"));
    }

    @Test
    void cancellingFreesDoctorSlot() {
        service.schedule("APT-1", "P1", "Alice", "D1", "Cardiology", tomorrow9am, "Consult");
        Appointment cancelled = service.cancel("APT-1");
        assertEquals(AppointmentStatus.CANCELLED, cancelled.getStatus());
        assertFalse(repository.isSlotTaken("D1", tomorrow9am));

        Appointment rebooked = service.schedule("APT-2", "P2", "Bob", "D1", "Cardiology", tomorrow9am, "Rebook");
        assertEquals("APT-2", rebooked.getId());
    }

    @Test
    void enforcesDailyDoctorCapAndRejectsPastBooking() {
        service.schedule("APT-1", "P1", "Alice", "D1", "Cardiology", tomorrow9am, "1");
        service.schedule("APT-2", "P2", "Bob", "D1", "Cardiology", tomorrow9am.plusHours(1), "2");

        assertThrows(IllegalStateException.class, () ->
                service.schedule("APT-3", "P3", "Carol", "D1", "Cardiology", tomorrow9am.plusHours(2), "Cap"));

        assertThrows(IllegalArgumentException.class, () ->
                service.schedule("APT-4", "P4", "Dan", "D2", "ENT", LocalDateTime.now(ZoneId.of("UTC")).minusDays(1), "Past"));
    }

    @Test
    void handlesMissingEntityAndBlankInputs() {
        assertThrows(EntityNotFoundException.class, () -> repository.cancel("UNKNOWN"));
        assertThrows(EntityNotFoundException.class, () -> repository.deleteById("UNKNOWN"));
        assertThrows(IllegalArgumentException.class, () ->
                new Appointment(" ", "P1", "Alice", "D1", "Cardiology", tomorrow9am, AppointmentStatus.SCHEDULED, ""));
        assertTrue(repository.findById(null).isEmpty());
        assertFalse(repository.existsById(null));
    }
}
