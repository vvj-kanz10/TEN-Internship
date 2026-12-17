package org.example;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BookingServiceTest {
    private final BookingService service = new BookingService(2);
    private final Patient patient = new Patient("Anu", 21);
    private final Doctor general = new GeneralPhysician("Meera");
    private final Doctor specialist = new Specialist("Ravi", "Cardiology");

    @Test
    void feesDependOnDoctorType() {
        List<Billable> doctors = List.of(general, specialist);
        assertEquals(900, doctors.stream().mapToInt(Billable::consultationFee).sum());
    }

    @Test
    void eachTypeDescribesItself() {
        assertEquals("Patient Anu, age 21", patient.describe());
        assertEquals("Dr. Meera (General Physician)", general.describe());
        assertEquals("Dr. Ravi (Cardiology)", specialist.describe());
    }

    @Test
    void sameSlotAllowedForDifferentDoctors() {
        service.book(patient, general, 1);
        service.book(patient, specialist, 1);
        assertEquals(2, service.count());
    }

    @Test
    void refusesDoubleBooking() {
        service.book(patient, general, 1);
        assertThrows(IllegalStateException.class, () -> service.book(patient, general, 1));
    }

    @Test
    void rejectsBadInput() {
        assertThrows(IllegalArgumentException.class, () -> service.book(null, general, 1));
        assertThrows(IllegalArgumentException.class, () -> service.book(patient, null, 1));
        assertThrows(IllegalArgumentException.class, () -> service.book(patient, general, 0));
        assertThrows(IllegalArgumentException.class, () -> service.book(patient, general, 3));
        assertThrows(IllegalArgumentException.class, () -> new BookingService(0));
        assertThrows(IllegalArgumentException.class, () -> new Patient(" ", 20));
        assertThrows(IllegalArgumentException.class, () -> new Patient("Anu", -1));
        assertThrows(IllegalArgumentException.class, () -> new Patient("Anu", 121));
        assertThrows(IllegalArgumentException.class, () -> new Specialist("Ravi", ""));
    }

    @Test
    void ageLimitsAreAllowed() {
        assertEquals(0, new Patient("Baby", 0).getAge());
        assertEquals(120, new Patient("Elder", 120).getAge());
    }
}
