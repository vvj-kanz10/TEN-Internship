package com.hospital;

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
class GlobalExceptionHandlerTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void returnsStructured404WithTraceId() throws Exception {
        mockMvc.perform(get("/api/v1/appointments/missing-99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("APPOINTMENT_NOT_FOUND"))
                .andExpect(jsonPath("$.traceId").isNotEmpty())
                .andExpect(jsonPath("$.path").value("/api/v1/appointments/missing-99"));
    }

    @Test
    void returnsStructured400ForValidationErrors() throws Exception {
        mockMvc.perform(post("/api/v1/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":\"\",\"doctorName\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.fieldErrors.id").exists())
                .andExpect(jsonPath("$.fieldErrors.doctorName").exists());
    }

    @Test
    void returnsStructured400ForMalformedJson() throws Exception {
        mockMvc.perform(post("/api/v1/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{broken-json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("MALFORMED_JSON"));
    }

    @Test
    void returns409OnDuplicateSlot() throws Exception {
        String slot = LocalDateTime.now().plusDays(3).withHour(11).withMinute(0).withSecond(0).withNano(0).toString();
        String payload1 = String.format("{\"id\":\"A1\",\"doctorName\":\"Dr. Rao\",\"slot\":\"%s\"}", slot);
        String payload2 = String.format("{\"id\":\"A2\",\"doctorName\":\"Dr. Rao\",\"slot\":\"%s\"}", slot);

        mockMvc.perform(post("/api/v1/appointments").contentType(MediaType.APPLICATION_JSON).content(payload1))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/appointments").contentType(MediaType.APPLICATION_JSON).content(payload2))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value("SLOT_ALREADY_BOOKED"));
    }
}
