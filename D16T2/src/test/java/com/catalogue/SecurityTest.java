package com.catalogue;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = {"app.admin.password=test-admin-pass",
        "app.jwt.secret=test-secret-test-secret-test-secret-123"})
@AutoConfigureMockMvc
class SecurityTest {
    @Autowired MockMvc mvc;
    @Autowired ProductRepository products;
    @Autowired JwtService jwt;

    private String login(String user, String password) throws Exception {
        String body = mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(credentials(user, password)))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return "Bearer " + new ObjectMapper().readTree(body).get("token").asText();
    }

    private static String credentials(String user, String password) {
        return "{\"username\":\"" + user + "\",\"password\":\"" + password + "\"}";
    }

    private static String item(String sku, String price) {
        return "{\"sku\":\"" + sku + "\",\"name\":\"Lamp\",\"price\":" + price + ",\"stock\":2}";
    }

    @Test
    void noTokenIsRejected() throws Exception {
        mvc.perform(get("/api/products")).andExpect(status().isUnauthorized());
    }

    @Test
    void brokenOrExpiredTokenIsRejected() throws Exception {
        mvc.perform(get("/api/products").header("Authorization", "Bearer junk"))
                .andExpect(status().isUnauthorized());
        String expired = new JwtService("test-secret-test-secret-test-secret-123", -1).create("admin", Role.ADMIN);
        mvc.perform(get("/api/products").header("Authorization", "Bearer " + expired))
                .andExpect(status().isUnauthorized());
        String otherKey = new JwtService("y".repeat(40), 5).create("admin", Role.ADMIN);
        mvc.perform(get("/api/products").header("Authorization", "Bearer " + otherKey))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void customerCanReadButNotWrite() throws Exception {
        mvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON)
                .content(credentials("buyer", "buyer-pass-1"))).andExpect(status().isCreated());
        String token = login("buyer", "buyer-pass-1");
        mvc.perform(get("/api/products/SKU-1").header("Authorization", token)).andExpect(status().isOk());
        mvc.perform(post("/api/products").header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON).content(item("C-1", "10")))
                .andExpect(status().isForbidden());
        mvc.perform(delete("/api/products/SKU-1").header("Authorization", token))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanAddAndDelete() throws Exception {
        String token = login("admin", "test-admin-pass");
        mvc.perform(post("/api/products").header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON).content(item("A-1", "10")))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/products").header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON).content(item("A-1", "10")))
                .andExpect(status().isConflict());
        mvc.perform(delete("/api/products/A-1").header("Authorization", token))
                .andExpect(status().isNoContent());
    }

    @Test
    void badInputIsRejected() throws Exception {
        String token = login("admin", "test-admin-pass");
        mvc.perform(post("/api/products").header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON).content(item("B-1", "-5")))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/products?size=1000").header("Authorization", token))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON)
                .content(credentials("ab", "short"))).andExpect(status().isBadRequest());
    }

    @Test
    void wrongPasswordAndDuplicateUsername() throws Exception {
        mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content(credentials("admin", "wrong-password"))).andExpect(status().isUnauthorized());
        mvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON)
                .content(credentials("admin", "another-pass"))).andExpect(status().isConflict());
    }

    @Test
    void handles20000Records() throws Exception {
        assertEquals(true, products.count() >= 19_999);
        String token = login("admin", "test-admin-pass");
        long start = System.nanoTime();
        mvc.perform(get("/api/products?page=199&size=100").header("Authorization", token))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].sku").exists());
        System.out.println("TIMING | Last page of 20000 through security | "
                + (System.nanoTime() - start) / 1_000_000 + " ms");
    }
}
