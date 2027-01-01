package com.attendance;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AttendanceServiceTest {
    private final LocalDate today = LocalDate.of(2026, 6, 15);

    @Mock StudentRepository students;
    @Mock AttendanceRepository attendance;
    private AttendanceService service;

    @BeforeEach
    void setUp() {
        Clock fixed = Clock.fixed(Instant.parse("2026-06-15T10:00:00Z"), ZoneOffset.UTC);
        service = new AttendanceService(students, attendance, fixed);
    }

    @Test
    void savesAValidMark() {
        when(students.findById("S0001")).thenReturn(Optional.of(new Student("S0001", "Asha")));
        when(attendance.save(any(Attendance.class))).thenAnswer(i -> i.getArgument(0));
        Attendance saved = service.mark("S0001", today, Status.PRESENT);
        assertEquals(today, saved.getDay());
        verify(attendance).save(saved);
    }

    @Test
    void refusesDuplicate() {
        when(students.findById("S0001")).thenReturn(Optional.of(new Student("S0001", "Asha")));
        when(attendance.existsByStudentIdAndDay("S0001", today)).thenReturn(true);
        assertThrows(IllegalStateException.class, () -> service.mark("S0001", today, Status.PRESENT));
        verify(attendance, never()).save(any());
    }

    @Test
    void refusesUnknownStudent() {
        when(students.findById("S9999")).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> service.mark("S9999", today, Status.PRESENT));
        verifyNoInteractions(attendance);
    }

    @Test
    void badInputNeverReachesTheDatabase() {
        assertThrows(IllegalArgumentException.class, () -> service.mark(" ", today, Status.PRESENT));
        assertThrows(IllegalArgumentException.class, () -> service.mark("S0001", null, Status.PRESENT));
        assertThrows(IllegalArgumentException.class, () -> service.mark("S0001", today, null));
        assertThrows(IllegalArgumentException.class, () -> service.mark("S0001", today.plusDays(1), Status.PRESENT));
        assertThrows(IllegalArgumentException.class, () -> service.summary(null));
        verifyNoInteractions(students, attendance);
    }

    @Test
    void calculatesSummary() {
        when(attendance.countByStudentId("S0001")).thenReturn(4L);
        when(attendance.countByStudentIdAndStatus("S0001", Status.PRESENT)).thenReturn(3L);
        assertEquals(75.0, service.summary("S0001").percentage());
    }

    @Test
    void noRecordsGivesZeroNotDivisionError() {
        assertEquals(0.0, service.summary("S0001").percentage());
    }

    @Test
    void databaseFailureIsNotHidden() {
        when(attendance.countByStudentId("S0001")).thenThrow(new RuntimeException("db down"));
        assertThrows(RuntimeException.class, () -> service.summary("S0001"));
    }
}
