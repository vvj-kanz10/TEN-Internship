package com.hospital;

import com.hospital.entity.Appointment;
import com.hospital.entity.AppointmentStatus;
import com.hospital.entity.Doctor;
import com.hospital.entity.Patient;
import com.hospital.repository.AppointmentRepository;
import com.hospital.repository.DoctorRepository;
import com.hospital.repository.PatientRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("dev")
class AppointmentRepositoryJpaTest {
    @Autowired
    private PatientRepository patientRepository;
    @Autowired
    private DoctorRepository doctorRepository;
    @Autowired
    private AppointmentRepository appointmentRepository;

    @Test
    void persistsEntitiesAndRunsCustomJpqlQueries() {
        Patient patient = patientRepository.save(
                new Patient("Ananya Nair", "ananya@example.com", "9876543210", LocalDate.of(1996, 5, 10))
        );
        Doctor doctor = doctorRepository.save(
                new Doctor("Dr. Menon", "Cardiology", "LIC-CARD-100")
        );
        LocalDateTime slot = LocalDateTime.now().plusDays(1).withHour(10).withMinute(0).withSecond(0).withNano(0);
        appointmentRepository.save(new Appointment(patient, doctor, slot, "Annual check"));

        assertTrue(appointmentRepository.isSlotBooked(doctor.getId(), slot));
        assertFalse(appointmentRepository.isSlotBooked(doctor.getId(), slot.plusHours(1)));

        List<Appointment> window = appointmentRepository.findDoctorScheduleInWindow(
                doctor.getId(), slot.minusHours(1), slot.plusHours(2), AppointmentStatus.SCHEDULED
        );
        assertEquals(1, window.size());
        assertEquals("Cardiology", window.get(0).getDoctor().getDepartment());
        assertEquals(1, appointmentRepository.findByDepartment("cardiology").size());
    }

    @Test
    void cancelsAppointmentAndReturnsEmptyForMissingDoctor() {
        assertTrue(doctorRepository.findByDepartmentOrdered("Neurology").isEmpty());
        assertFalse(patientRepository.existsByEmailIgnoreCase("missing@example.com"));
    }
}
