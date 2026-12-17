package org.example;

public record Appointment(Patient patient, Doctor doctor, int slot) {
    public String summary() {
        return "Slot " + slot + ": " + patient.describe() + " with " + doctor.describe()
                + ", fee Rs." + doctor.consultationFee();
    }
}
