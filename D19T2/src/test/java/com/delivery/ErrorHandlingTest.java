package com.delivery;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.doThrow;

@SpringBootTest(properties = "delivery.seed.count=35000")
@AutoConfigureMockMvc
class ErrorHandlingTest {
    @Autowired MockMvc mvc;
    @SpyBean OrderService service;

    private static final String GOOD = "{\"id\":\"NEW-1\",\"customer\":\"Asha\",\"amount\":250}";

    @Test void lastOfThirtyFiveThousandIsFound() throws Exception {
        long start = System.nanoTime();
        mvc.perform(get("/api/orders/ORD-0035000")).andExpect(status().isOk());
        System.out.println("TIMING Get one order : " + (System.nanoTime() - start) / 1_000_000 + " ms");
    }

    @Test void unknownOrderGives404() throws Exception {
        long start = System.nanoTime();
        mvc.perform(get("/api/orders/nope"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("No such order: nope"));
        System.out.println("TIMING 404 error reply : " + (System.nanoTime() - start) / 1_000_000 + " ms");
    }

    @Test void duplicateAndBadMoveGive409() throws Exception {
        mvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON).content(GOOD))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON).content(GOOD))
                .andExpect(status().isConflict());
        mvc.perform(patch("/api/orders/NEW-1/status").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"DELIVERED\"}"))
                .andExpect(status().isConflict());
    }

    @Test void invalidFieldsAreListed() throws Exception {
        mvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":\"bad id!\",\"customer\":\" \",\"amount\":-1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.id").exists())
                .andExpect(jsonPath("$.fields.customer").exists())
                .andExpect(jsonPath("$.fields.amount").exists());
    }

    @Test void springErrorsAreCleanToo() throws Exception {
        mvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON).content("{broken"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/orders").contentType(MediaType.TEXT_PLAIN).content("hi"))
                .andExpect(status().isUnsupportedMediaType());
        mvc.perform(delete("/api/orders/ORD-0000001")).andExpect(status().isMethodNotAllowed());
        mvc.perform(get("/no/such/page")).andExpect(status().isNotFound());
    }

    @Test void unexpectedErrorHidesDetails() throws Exception {
        doThrow(new RuntimeException("secret internal detail")).when(service).get("BOOM");
        mvc.perform(get("/api/orders/BOOM"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.errorId").exists())
                .andExpect(jsonPath("$.detail").value("Something went wrong"));
    }
}
