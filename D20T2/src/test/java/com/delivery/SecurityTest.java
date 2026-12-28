package com.delivery;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@SpringBootTest(properties = {"delivery.seed.count=40000", "app.admin.password=test-admin-pass",
        "app.jwt.secret=", "app.jwt.expiry-minutes=30"})
@AutoConfigureMockMvc
class SecurityTest {
    @Autowired MockMvc mvc;

    private static MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder r, String body) {
        return r.contentType(MediaType.APPLICATION_JSON).content(body);
    }

    private static String creds(String user, String pass) {
        return "{\"username\":\"" + user + "\",\"password\":\"" + pass + "\"}";
    }

    private String login(String user, String pass) throws Exception {
        String body = mvc.perform(json(post("/auth/login"), creds(user, pass)))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return "Bearer " + JsonPath.read(body, "$.token");
    }

    private String customer(String name) throws Exception {
        mvc.perform(json(post("/auth/register"), creds(name, "password123"))).andExpect(status().isCreated());
        return login(name, "password123");
    }

    @Test void noTokenOrBrokenTokenIs401() throws Exception {
        mvc.perform(get("/api/orders")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/orders").header("Authorization", "Bearer junk")).andExpect(status().isUnauthorized());
        String good = customer("tamper");
        mvc.perform(get("/api/orders").header("Authorization", good.substring(0, good.length() - 4) + "AAAA"))
                .andExpect(status().isUnauthorized());
    }

    @Test void customersSeeOnlyTheirOwnOrders() throws Exception {
        String asha = customer("asha");
        String ben = customer("ben");
        String body = mvc.perform(json(post("/api/orders"), "{\"amount\":250}").header("Authorization", asha))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        String id = JsonPath.read(body, "$.id");
        mvc.perform(get("/api/orders/" + id).header("Authorization", asha)).andExpect(status().isOk());
        mvc.perform(get("/api/orders/" + id).header("Authorization", ben)).andExpect(status().isNotFound());
        mvc.perform(get("/api/orders/ORD-0040000").header("Authorization", ben)).andExpect(status().isNotFound());
        mvc.perform(get("/api/orders").header("Authorization", ben))
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test void onlyAdminChangesStatus() throws Exception {
        String user = customer("carl");
        String admin = login("admin", "test-admin-pass");
        var change = "{\"status\":\"PREPARING\"}";
        mvc.perform(json(patch("/api/orders/ORD-0000001/status"), change).header("Authorization", user))
                .andExpect(status().isForbidden());
        mvc.perform(json(patch("/api/orders/ORD-0000001/status"), change).header("Authorization", admin))
                .andExpect(status().isOk());
        mvc.perform(json(patch("/api/orders/ORD-0000001/status"), change).header("Authorization", admin))
                .andExpect(status().isConflict());
        long start = System.nanoTime();
        mvc.perform(get("/api/orders/ORD-0040000").header("Authorization", admin)).andExpect(status().isOk());
        System.out.println("TIMING Token check and get one order : " + (System.nanoTime() - start) / 1_000_000 + " ms");
    }

    @Test void badInputAndBadLoginAreRefused() throws Exception {
        String user = customer("dina");
        for (String body : new String[] {"{}", "{\"amount\":-1}", "{\"amount\":1.005}", "{broken"})
            mvc.perform(json(post("/api/orders"), body).header("Authorization", user))
                    .andExpect(status().isBadRequest());
        mvc.perform(json(post("/auth/register"), creds("x", "short"))).andExpect(status().isBadRequest());
        mvc.perform(json(post("/auth/register"), creds("dina", "password123"))).andExpect(status().isConflict());
        mvc.perform(json(post("/auth/register"), creds("admin", "password123"))).andExpect(status().isConflict());
        long start = System.nanoTime();
        mvc.perform(json(post("/auth/login"), creds("dina", "wrongpassword"))).andExpect(status().isUnauthorized());
        System.out.println("TIMING Password check : " + (System.nanoTime() - start) / 1_000_000 + " ms");
    }
}
