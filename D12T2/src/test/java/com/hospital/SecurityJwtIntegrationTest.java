package com.hospital;

import com.hospital.security.JwtService;
import com.hospital.security.Role;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "app.jwt.secret=dGVzdC1zZWNyZXQta2V5LWZvci1qdW5pdC1vbmx5LTMyLWJ5dGVzIQ==",
        "app.jwt.expiration-seconds=3600"
})
class SecurityJwtIntegrationTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private JwtService jwtService;

    @Test
    void rejectsUnauthenticatedAccessWith401() throws Exception {
        mockMvc.perform(get("/api/v1/appointments/doctors"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void enforcesRoleBasedAccessControls() throws Exception {
        String patientToken = jwtService.generateToken("ananya", Role.PATIENT);
        String doctorToken = jwtService.generateToken("dr_rao", Role.DOCTOR);
        String adminToken = jwtService.generateToken("admin", Role.ADMIN);

        // Patient can book, cannot complete or access admin audit
        mockMvc.perform(post("/api/v1/appointments")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + patientToken))
                .andExpect(status().isCreated());

        mockMvc.perform(patch("/api/v1/appointments/A1/complete")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + patientToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/admin/audit")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + doctorToken))
                .andExpect(status().isForbidden());

        // Doctor can complete; Admin can access audit
        mockMvc.perform(patch("/api/v1/appointments/A1/complete")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + doctorToken))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/admin/audit")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isOk());
    }

    @Test
    void rejectsTamperedToken() throws Exception {
        assertFalse(jwtService.isValid("eyJhbGciOiJIUzI1NiJ9.tampered.signature"));
        mockMvc.perform(get("/api/v1/admin/audit")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer invalid.jwt.token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void registersPatientAndLogsIn() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"patient1\",\"password\":\"StrongPass123!\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.role").value("PATIENT"));

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"patient1\",\"password\":\"WrongPass!\"}"))
                .andExpect(status().isUnauthorized());
    }
}
