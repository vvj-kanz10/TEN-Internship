package com.hospital;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hospital.dto.CreateAppointmentRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AppointmentControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createsFiltersAndCancelsAppointment() throws Exception {
        LocalDateTime future = LocalDateTime.now().plusDays(2).withHour(10).withMinute(30).withSecond(0).withNano(0);
        CreateAppointmentRequest req = new CreateAppointmentRequest(
                "Ananya Nair", "ananya@example.com", "Dr. Rao", "Cardiology", future, "Routine check"
        );

        String body = mockMvc.perform(post("/api/v1/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.department").value("Cardiology"))
                .andReturn().getResponse().getContentAsString();

        String id = objectMapper.readTree(body).get("id").asText();

        mockMvc.perform(get("/api/v1/appointments")
                        .param("department", "Cardiology")
                        .param("doctor", "Rao")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(id));

        mockMvc.perform(patch("/api/v1/appointments/" + id + "/cancel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    @Test
    void rejectsInvalidEmailAndPastAppointment() throws Exception {
        CreateAppointmentRequest bad = new CreateAppointmentRequest(
                "A", "not-an-email", "Dr. X", "ENT", LocalDateTime.now().minusDays(1), "Invalid"
        );

        mockMvc.perform(post("/api/v1/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bad)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.patientEmail").exists())
                .andExpect(jsonPath("$.details.appointmentTime").exists());
    }

    @Test
    void returnsCorsHeadersForAllowedOrigin() throws Exception {
        mockMvc.perform(options("/api/v1/appointments")
                        .header("Origin", "http://localhost:3000")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3000"));
    }

    @Test
    void returnsNotFoundForUnknownId() throws Exception {
        mockMvc.perform(get("/api/v1/appointments/does-not-exist"))
                .andExpect(status().isNotFound());
    }
}
