package com.catalogue;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = {"catalogue.seed.count=10000",
        "catalogue.cors.allowed-origins=http://localhost:3000"})
@AutoConfigureMockMvc
class ProductApiTest {
    @Autowired MockMvc mvc;

    private static String body(String id, String price) {
        return "{\"id\":\"" + id + "\",\"name\":\"Test item\",\"category\":\"Testing\",\"price\":" + price + ",\"stock\":1}";
    }

    @Test void searchPagesThroughTenThousandRecords() throws Exception {
        mvc.perform(get("/api/products").param("maxPrice", "5000").param("size", "5").param("category", "books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(5))
                .andExpect(jsonPath("$.items[0].category").value("Books"));
        mvc.perform(get("/api/products/P010000")).andExpect(status().isOk());
    }

    @Test void pageBeyondTheEndIsEmpty() throws Exception {
        mvc.perform(get("/api/products").param("page", "2000000000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(0));
    }

    @Test void badQueryParametersGive400() throws Exception {
        mvc.perform(get("/api/products").param("size", "0")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/products").param("page", "-1")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/products").param("page", "abc")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/products").param("sort", "colour")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/products").param("minPrice", "9").param("maxPrice", "1"))
                .andExpect(status().isBadRequest());
    }

    @Test void unknownIdGives404() throws Exception {
        mvc.perform(get("/api/products/nope")).andExpect(status().isNotFound());
    }

    @Test void createThenDuplicate() throws Exception {
        mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON).content(body("NEW-1", "9.99")))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/products/NEW-1"));
        mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON).content(body("NEW-1", "9.99")))
                .andExpect(status().isConflict());
    }

    @Test void invalidBodiesGive400() throws Exception {
        mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON).content(body("bad id!", "1")))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON).content(body("N2", "-1")))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON).content("{broken"))
                .andExpect(status().isBadRequest());
    }

    @Test void corsAllowsOnlyListedOrigins() throws Exception {
        mvc.perform(options("/api/products").header("Origin", "http://localhost:3000")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3000"));
        mvc.perform(options("/api/products").header("Origin", "http://evil.example")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isForbidden());
    }
}
