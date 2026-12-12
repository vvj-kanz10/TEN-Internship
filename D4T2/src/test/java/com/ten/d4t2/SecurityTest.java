package com.ten.d4t2;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "app.admin.password=test-admin-pass")
@AutoConfigureMockMvc
class SecurityTest {

    @Autowired
    MockMvc mvc;

    private final ObjectMapper json = new ObjectMapper();

    private ResultActions send(String path, String username, String password) throws Exception {
        return mvc.perform(post(path)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(
                        Map.of("username", username, "password", password))));
    }

    private String token(String username, String password) throws Exception {
        String body = send("/api/auth/login", username, password)
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + json.readTree(body).get("token").asText();
    }

    @Test
    void noTokenIsUnauthorized() throws Exception {
        mvc.perform(get("/api/user/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void badTokenIsUnauthorized() throws Exception {
        mvc.perform(get("/api/user/me").header("Authorization", "Bearer not.a.token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void userCanReadProfileButNotAdminRoute() throws Exception {
        send("/api/auth/register", "asha", "password123").andExpect(status().isCreated());
        String auth = token("asha", "password123");

        mvc.perform(get("/api/user/me").header("Authorization", auth))
                .andExpect(status().isOk());
        mvc.perform(get("/api/admin/users").header("Authorization", auth))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanListUsers() throws Exception {
        mvc.perform(get("/api/admin/users")
                        .header("Authorization", token("admin", "test-admin-pass")))
                .andExpect(status().isOk());
    }

    @Test
    void wrongPasswordIsUnauthorized() throws Exception {
        send("/api/auth/login", "admin", "wrong-password").andExpect(status().isUnauthorized());
    }

    @Test
    void duplicateUsernameIsRejected() throws Exception {
        send("/api/auth/register", "Admin", "password123").andExpect(status().isConflict());
    }

    @Test
    void weakInputIsRejected() throws Exception {
        send("/api/auth/register", "ab", "123").andExpect(status().isBadRequest());
    }
}
