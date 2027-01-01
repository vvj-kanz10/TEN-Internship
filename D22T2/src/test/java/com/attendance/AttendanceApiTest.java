package com.attendance;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest
@AutoConfigureMockMvc
class AttendanceApiTest {
    @Autowired MockMvc mvc;

    private ResultActions mark(String json) throws Exception {
        return mvc.perform(post("/api/attendance").contentType(MediaType.APPLICATION_JSON).content(json));
    }

    @Test
    void filtersAndPagesFiftyThousandRecords() throws Exception {
        long start = System.nanoTime();
        mvc.perform(get("/api/attendance?size=5")).andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(5));
        System.out.println("TIMING List page from all records : " + (System.nanoTime() - start) / 1_000_000 + " ms");
        start = System.nanoTime();
        mvc.perform(get("/api/attendance?studentId=S0001")).andExpect(jsonPath("$.total").value(100));
        System.out.println("TIMING One student's records : " + (System.nanoTime() - start) / 1_000_000 + " ms");
        mvc.perform(get("/api/attendance/summary/S0001")).andExpect(jsonPath("$.total").value(100));
    }

    @Test
    void marksOnceThenRefusesDuplicate() throws Exception {
        String json = "{\"studentId\":\"S9999\",\"date\":\"" + LocalDate.now() + "\",\"status\":\"PRESENT\"}";
        mark(json).andExpect(status().isCreated());
        mark(json).andExpect(status().isConflict());
    }

    @Test
    void badInputIsRejected() throws Exception {
        mark("{\"studentId\":\"x\",\"date\":\"2999-01-01\",\"status\":\"PRESENT\"}")
                .andExpect(status().isBadRequest());
        mark("not json").andExpect(status().isBadRequest());
        for (String url : new String[] {"?size=1000", "?page=-1", "?studentId=bad", "?status=LATE",
                "?from=2026-02-02&to=2026-01-01", "?from=yesterday"}) {
            mvc.perform(get("/api/attendance" + url)).andExpect(status().isBadRequest());
        }
        mvc.perform(get("/api/attendance/summary/S8888")).andExpect(status().isNotFound());
    }

    @Test
    void corsAllowsOnlyTheConfiguredOrigin() throws Exception {
        mvc.perform(options("/api/attendance").header("Origin", "http://localhost:3000")
                .header("Access-Control-Request-Method", "GET")).andExpect(status().isOk());
        mvc.perform(options("/api/attendance").header("Origin", "http://evil.example")
                .header("Access-Control-Request-Method", "GET")).andExpect(status().isForbidden());
    }
}
