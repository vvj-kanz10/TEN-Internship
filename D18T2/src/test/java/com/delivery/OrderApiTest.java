package com.delivery;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@SpringBootTest(properties = {"delivery.seed.count=30000",
        "delivery.cors.allowed-origins=http://localhost:3000"})
@AutoConfigureMockMvc
class OrderApiTest {
    @Autowired MockMvc mvc;

    private static MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder request, String body) {
        return request.contentType(MediaType.APPLICATION_JSON).content(body);
    }

    @Test void filtersSortsAndPagesThirtyThousandOrders() throws Exception {
        mvc.perform(get("/api/orders").param("status", "PLACED").param("size", "5")
                        .param("sort", "amount").param("direction", "desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(5))
                .andExpect(jsonPath("$.items[0].status").value("PLACED"))
                .andExpect(jsonPath("$.total").value(6000));
        mvc.perform(get("/api/orders/ORD-0030000")).andExpect(status().isOk());
    }

    @Test void pageBeyondTheEndIsEmpty() throws Exception {
        mvc.perform(get("/api/orders").param("page", "2000000000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(0));
    }

    @Test void badQueryParametersGive400() throws Exception {
        String[][] bad = {{"size", "0"}, {"size", "101"}, {"page", "-1"}, {"page", "abc"},
                {"sort", "colour"}, {"direction", "up"}, {"status", "LOST"}, {"minAmount", "-1"}};
        for (String[] p : bad)
            mvc.perform(get("/api/orders").param(p[0], p[1])).andExpect(status().isBadRequest());
        mvc.perform(get("/api/orders").param("minAmount", "9").param("maxAmount", "1"))
                .andExpect(status().isBadRequest());
    }

    @Test void createDuplicateAndMove() throws Exception {
        String body = "{\"id\":\"NEW-1\",\"customer\":\"Asha\",\"amount\":250}";
        mvc.perform(json(post("/api/orders"), body))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/orders/NEW-1"));
        mvc.perform(json(post("/api/orders"), body)).andExpect(status().isConflict());
        mvc.perform(json(patch("/api/orders/NEW-1/status"), "{\"status\":\"PREPARING\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PREPARING"));
        mvc.perform(json(patch("/api/orders/NEW-1/status"), "{\"status\":\"DELIVERED\"}"))
                .andExpect(status().isConflict());
    }

    @Test void invalidBodiesGive400() throws Exception {
        String[] bad = {"{broken", "{}",
                "{\"id\":\"bad id!\",\"customer\":\"A\",\"amount\":1}",
                "{\"id\":\"N2\",\"customer\":\" \",\"amount\":1}",
                "{\"id\":\"N2\",\"customer\":\"A\",\"amount\":-1}"};
        for (String body : bad)
            mvc.perform(json(post("/api/orders"), body)).andExpect(status().isBadRequest());
    }

    @Test void unknownIdGives404() throws Exception {
        mvc.perform(get("/api/orders/nope")).andExpect(status().isNotFound());
        mvc.perform(json(patch("/api/orders/nope/status"), "{\"status\":\"PREPARING\"}"))
                .andExpect(status().isNotFound());
    }

    @Test void corsAllowsOnlyListedOrigins() throws Exception {
        mvc.perform(options("/api/orders").header("Origin", "http://localhost:3000")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3000"));
        mvc.perform(options("/api/orders").header("Origin", "http://evil.example")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isForbidden());
    }

    @Test void printsRequestTimings() throws Exception {
        String[] urls = {"/api/orders", "/api/orders?status=PLACED",
                "/api/orders?customer=Customer 7", "/api/orders?sort=amount&direction=desc",
                "/api/orders/ORD-0030000"};
        for (String url : urls) {
            long start = System.nanoTime();
            mvc.perform(get(url)).andExpect(status().isOk());
            System.out.println("TIMING " + url + " : " + (System.nanoTime() - start) / 1_000_000 + " ms");
        }
    }
}
