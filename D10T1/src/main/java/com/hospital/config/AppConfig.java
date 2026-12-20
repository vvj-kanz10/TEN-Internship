package com.hospital.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.ZoneId;
import java.util.Properties;

public final class AppConfig {
    private final String appName;
    private final String env;
    private final ZoneId timezone;
    private final int maxAppointmentsPerDoctorPerDay;
    private final int slotDurationMinutes;

    public AppConfig(String appName, String env, ZoneId timezone, int maxAppointmentsPerDoctorPerDay, int slotDurationMinutes) {
        if (maxAppointmentsPerDoctorPerDay <= 0) {
            throw new IllegalArgumentException("maxAppointmentsPerDoctorPerDay must be positive");
        }
        if (slotDurationMinutes <= 0) {
            throw new IllegalArgumentException("slotDurationMinutes must be positive");
        }
        this.appName = appName;
        this.env = env;
        this.timezone = timezone;
        this.maxAppointmentsPerDoctorPerDay = maxAppointmentsPerDoctorPerDay;
        this.slotDurationMinutes = slotDurationMinutes;
    }

    public static AppConfig load(Path path) {
        Properties props = new Properties();
        if (path != null && Files.exists(path)) {
            try (InputStream in = Files.newInputStream(path)) {
                props.load(in);
            } catch (IOException ex) {
                throw new IllegalStateException("Failed to load configuration from " + path, ex);
            }
        }
        String appName = props.getProperty("app.name", "Hospital Appointment Booking");
        String env = System.getenv().getOrDefault("APP_ENV", "development");
        String tzRaw = System.getenv().getOrDefault("APP_TIMEZONE", "UTC");
        int maxPerDay = parsePositiveInt(
                System.getenv().getOrDefault("MAX_APPOINTMENTS_PER_DOCTOR_PER_DAY", "20"),
                20
        );
        int slotMinutes = parsePositiveInt(props.getProperty("booking.slot-duration-minutes", "30"), 30);
        return new AppConfig(appName, env, ZoneId.of(tzRaw), maxPerDay, slotMinutes);
    }

    private static int parsePositiveInt(String raw, int fallback) {
        try {
            int val = Integer.parseInt(raw.trim());
            return val > 0 ? val : fallback;
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }

    public String getAppName() { return appName; }
    public String getEnv() { return env; }
    public ZoneId getTimezone() { return timezone; }
    public int getMaxAppointmentsPerDoctorPerDay() { return maxAppointmentsPerDoctorPerDay; }
    public int getSlotDurationMinutes() { return slotDurationMinutes; }
}
