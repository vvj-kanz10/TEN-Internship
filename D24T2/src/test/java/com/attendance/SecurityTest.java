package com.attendance;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDate;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@SpringBootTest(properties = "app.admin.password=test-only-password")
@AutoConfigureMockMvc
class SecurityTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    private ResultActions send(MockHttpServletRequestBuilder req, String token, Object body) throws Exception {
        if (token != null) req.header("Authorization", "Bearer " + token);
        if (body != null) req.contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(body));
        return mvc.perform(req);
    }

    private String login(String user, String password) throws Exception {
        String body = send(post("/auth/login"), null, Map.of("username", user, "password", password))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return json.readTree(body).get("token").asText();
    }

    private String createAndLogin(String user, String role) throws Exception {
        String admin = login("admin", "test-only-password");
        send(post("/api/users"), admin, Map.of("username", user, "password", "password123", "role", role))
                .andExpect(status().isCreated());
        return login(user, "password123");
    }

    @Test
    void missingOrChangedTokenIsRefused() throws Exception {
        send(get("/api/attendance/me"), null, null).andExpect(status().isUnauthorized());
        String token = login("admin", "test-only-password");
        String changed = token.substring(0, token.lastIndexOf('.') + 1) + "AAAA";
        send(get("/api/attendance/S0001"), changed, null).andExpect(status().isUnauthorized());
        send(post("/auth/login"), null, Map.of("username", "admin", "password", "wrong-password"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rolesAreEnforced() throws Exception {
        String student = createAndLogin("S0001", "STUDENT");
        String teacher = createAndLogin("teacher1", "TEACHER");
        var mark = Map.of("studentId", "S0001", "date", LocalDate.now().toString(), "status", "PRESENT");

        long start = System.nanoTime();
        send(get("/api/attendance/me"), student, null).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(100));
        System.out.println("TIMING Student reads own records : " + (System.nanoTime() - start) / 1_000_000 + " ms");

        send(get("/api/attendance/S0002"), student, null).andExpect(status().isForbidden());
        send(post("/api/attendance"), student, mark).andExpect(status().isForbidden());
        send(post("/api/users"), teacher, Map.of()).andExpect(status().isForbidden());
        send(post("/api/attendance"), teacher, mark).andExpect(status().isCreated());
        send(post("/api/attendance"), teacher, mark).andExpect(status().isConflict());
        send(get("/api/attendance/S0002"), teacher, null).andExpect(status().isOk());
    }

    @Test
    void badInputAndDuplicateUsers() throws Exception {
        String admin = login("admin", "test-only-password");
        send(post("/api/users"), admin, Map.of("username", "x", "password", "short", "role", "STUDENT"))
                .andExpect(status().isBadRequest());
        send(post("/api/users"), admin, Map.of("username", "admin", "password", "password123", "role", "STUDENT"))
                .andExpect(status().isConflict());
        send(post("/api/attendance"), admin, Map.of("studentId", "bad")).andExpect(status().isBadRequest());
    }
}
