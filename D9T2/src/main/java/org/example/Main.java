package org.example;

public class Main {
    public static void main(String[] args) {
        try {
            Settings settings = Settings.load();
            int slots = settings.positiveNumber("slots.per.day");
            BookingService service = new BookingService(slots);
            Patient patient = new Patient("Anu", 21);

            System.out.println(settings.text("hospital.name"));
            System.out.println(service.book(patient, new GeneralPhysician("Meera"), 1).summary());
            System.out.println(service.book(patient, new Specialist("Ravi", "Cardiology"), 2).summary());

            int total = settings.positiveNumber("timing.bookings");
            System.out.printf("Time for %d bookings: %.2f ms%n", total, timeBookings(total, slots));
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    static double timeBookings(int total, int slots) {
        BookingService service = new BookingService(slots);
        Patient patient = new Patient("Test", 30);
        Doctor doctor = null;
        long start = System.nanoTime();
        for (int i = 0; i < total; i++) {
            if (i % slots == 0) {
                doctor = new GeneralPhysician("Doctor" + i);
            }
            service.book(patient, doctor, i % slots + 1);
        }
        return (System.nanoTime() - start) / 1_000_000.0;
    }
}
