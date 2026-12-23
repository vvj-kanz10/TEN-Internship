package com.catalogue;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.doThrow;

@SpringBootTest
@AutoConfigureMockMvc
class ErrorHandlingTest {
    @Autowired MockMvc mvc;
    @SpyBean ProductStore store;

    private static final String GOOD = "{\"sku\":\"NEW-1\",\"name\":\"Lamp\",\"price\":499,\"stock\":5}";

    @Test
    void createsThenRejectsDuplicate() throws Exception {
        mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON).content(GOOD))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON).content(GOOD))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.traceId").exists());
    }

    @Test
    void notFound() throws Exception {
        mvc.perform(get("/api/products/NOPE"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("No product with sku NOPE"));
    }

    @Test
    void listsFieldErrors() throws Exception {
        mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sku\":\"bad sku!\",\"name\":\"\",\"price\":-1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.sku").exists())
                .andExpect(jsonPath("$.fields.name").exists())
                .andExpect(jsonPath("$.fields.price").exists())
                .andExpect(jsonPath("$.fields.stock").exists());
    }

    @Test
    void edgeCases() throws Exception {
        mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON).content("{oops"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/products?page=abc")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/products?size=101")).andExpect(status().isBadRequest());
        mvc.perform(delete("/api/products/SKU-1")).andExpect(status().isMethodNotAllowed());
        mvc.perform(post("/api/products").contentType(MediaType.TEXT_PLAIN).content("hi"))
                .andExpect(status().isUnsupportedMediaType());
        mvc.perform(get("/api/nothing")).andExpect(status().isNotFound());
    }

    @Test
    void unexpectedErrorHidesDetails() throws Exception {
        doThrow(new IllegalStateException("secret-db-password")).when(store).find("BOOM");
        mvc.perform(get("/api/products/BOOM"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("Something went wrong"))
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString("secret"))));
    }

    @Test
    void handles15000Records() throws Exception {
        timed("First page", "/api/products?size=100", 200);
        timed("Last page", "/api/products?page=149&size=100", 200);
        timed("Lookup by sku", "/api/products/SKU-15000", 200);
        timed("Handled 404", "/api/products/SKU-15001", 404);
    }

    private void timed(String label, String url, int expected) throws Exception {
        long start = System.nanoTime();
        mvc.perform(get(url)).andExpect(status().is(expected));
        LoggerFactory.getLogger(getClass()).info("TIMING | {} | {} ms", label,
                (System.nanoTime() - start) / 1_000_000.0);
    }
}
