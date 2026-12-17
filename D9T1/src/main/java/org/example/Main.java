package org.example;

public class Main {
    public static void main(String[] args) {
        long start = System.nanoTime();
        try {
            Settings settings = Settings.load();
            AppointmentBook book = new AppointmentBook(settings.positiveNumber("slots.per.day"));

            System.out.println(settings.text("hospital.name"));
            System.out.println(book.book("Anu", 1));
            System.out.println("Free slots: " + book.freeSlots());
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }
        System.out.printf("Run time: %.2f ms%n", (System.nanoTime() - start) / 1_000_000.0);
    }
}
