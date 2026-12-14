package org.example.d6t2;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class BookControllerTest {
    @Autowired
    private MockMvc mvc;

    private ResultActions postJson(String json) throws Exception {
        return mvc.perform(post("/api/books").contentType(MediaType.APPLICATION_JSON).content(json));
    }

    @Test
    void addsAndSearchesByQueryParameter() throws Exception {
        postJson("{\"title\":\"Effective Java\",\"author\":\"Joshua Bloch\",\"year\":2018}")
                .andExpect(status().isCreated());
        mvc.perform(get("/api/books").param("author", "bloch"))
                .andExpect(jsonPath("$[0].title").value("Effective Java"));
    }

    @Test
    void emptyListAndEmptyInput() throws Exception {
        mvc.perform(get("/api/books")).andExpect(content().json("[]"));
        postJson("").andExpect(status().isBadRequest());
        postJson("{}").andExpect(status().isBadRequest());
        postJson("{\"title\":\" \",\"author\":\"A\",\"year\":2000}").andExpect(status().isBadRequest());
    }

    @Test
    void veryLargeInputIsRejected() throws Exception {
        postJson("{\"title\":\"" + "a".repeat(100_000) + "\",\"author\":\"A\",\"year\":2000}")
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/books").param("limit", "1000000")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/books").param("author", "a".repeat(61))).andExpect(status().isBadRequest());
    }

    @Test
    void wrongTypeInputIsRejected() throws Exception {
        postJson("{\"title\":\"T\",\"author\":\"A\",\"year\":\"abc\"}").andExpect(status().isBadRequest());
        mvc.perform(get("/api/books").param("limit", "abc")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/books/abc")).andExpect(status().isBadRequest());
    }

    @Test
    void missingBookIs404() throws Exception {
        mvc.perform(get("/api/books/99")).andExpect(status().isNotFound());
    }

    @Test
    void corsAllowsOnlyTheFrontend() throws Exception {
        mvc.perform(options("/api/books").header("Origin", "http://localhost:3000")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3000"));
        mvc.perform(options("/api/books").header("Origin", "http://evil.example")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isForbidden());
    }
}
