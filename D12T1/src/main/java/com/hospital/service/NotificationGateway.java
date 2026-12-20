package com.hospital.service;

public interface NotificationGateway {
    void sendBookingConfirmation(String patientId, String appointmentId);
    void sendCancellationNotice(String patientId, String appointmentId);
}
