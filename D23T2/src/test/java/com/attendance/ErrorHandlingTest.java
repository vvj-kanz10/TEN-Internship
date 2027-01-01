package com.attendance;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ErrorHandlingTest {
    private static final String URL = "/api/students/S0001/attendance";

    @Autowired MockMvc mvc;
    @SpyBean AttendanceService service;

    private void post400(String body) throws Exception {
        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errorId").exists());
    }

    @Test
    void readsOneStudentFromFiftyFiveThousandRecords() throws Exception {
        long start = System.nanoTime();
        mvc.perform(get(URL)).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(100));
        System.out.println("TIMING One student's records : " + (System.nanoTime() - start) / 1_000_000 + " ms");
    }

    @Test
    void badInputGives400() throws Exception {
        post400("");
        post400("{oops");
        post400("{}");
        post400("{\"date\":\"2999-01-01\",\"status\":\"PRESENT\"}");
        post400("{\"date\":\"2026-01-01\",\"status\":\"LATE\"}");
    }

    @Test
    void notFoundConflictAndMethodErrors() throws Exception {
        mvc.perform(get("/api/students/S9999/attendance")).andExpect(status().isNotFound());
        mvc.perform(get("/nope")).andExpect(status().isNotFound());
        mvc.perform(delete(URL)).andExpect(status().isMethodNotAllowed());
        mvc.perform(post(URL).contentType(MediaType.TEXT_PLAIN).content("x"))
                .andExpect(status().isUnsupportedMediaType());
        String yesterday = "{\"date\":\"" + LocalDate.now().minusDays(1) + "\",\"status\":\"PRESENT\"}";
        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(yesterday))
                .andExpect(status().isConflict());
    }

    @Test
    void unexpectedErrorsHideDetails() throws Exception {
        doThrow(new IllegalStateException("secret internal detail")).when(service).of(anyString());
        mvc.perform(get(URL)).andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("Something went wrong"));
    }
}
