package com.hospital;

import com.hospital.config.AppConfig;
import com.hospital.model.Appointment;
import com.hospital.repository.AppointmentRepository;
import com.hospital.service.BookingService;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        long startNanos = System.nanoTime();
        AppConfig config = AppConfig.load(Path.of("config/app.properties"));
        AppointmentRepository repository = new AppointmentRepository();
        BookingService service = new BookingService(repository, config);

        LocalDateTime base = LocalDateTime.now(config.getTimezone()).plusDays(1).withHour(9).withMinute(0).withSecond(0).withNano(0);
        service.schedule("APT-101", "PAT-01", "Ananya Nair", "DOC-CARD-1", "Cardiology", base.plusHours(2), "Follow-up");
        service.schedule("APT-102", "PAT-02", "Rahul Menon", "DOC-ORTH-1", "Orthopedics", base, "Knee pain");
        service.schedule("APT-103", "PAT-03", "Meera Das", "DOC-CARD-1", "Cardiology", base.plusMinutes(30), "ECG review");

        List<Appointment> sorted = service.getSchedule();
        System.out.printf("%s [env=%s, tz=%s]%n", config.getAppName(), config.getEnv(), config.getTimezone());
        System.out.println("Departments (sorted Set): " + repository.listDepartments());
        System.out.println("Appointments (sorted List):");
        for (Appointment appt : sorted) {
            System.out.println("  - " + appt);
        }
        double elapsedMs = (System.nanoTime() - startNanos) / 1_000_000.0;
        System.out.printf("Completed in %.2f ms%n", elapsedMs);
    }
}
