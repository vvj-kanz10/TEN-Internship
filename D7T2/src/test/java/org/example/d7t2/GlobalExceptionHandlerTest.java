package org.example.d7t2;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {"library.max-books=3", "library.max-loans-per-member=1"})
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class GlobalExceptionHandlerTest {
    @Autowired MockMvc mvc;
    @SpyBean LibraryService service;

    private ResultActions send(String url, String body) throws Exception {
        return mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private ResultActions add(String title) throws Exception {
        return send("/books", "{\"title\":\"" + title + "\",\"author\":\"A\"}");
    }

    @Test
    void missingBookGives404() throws Exception {
        mvc.perform(get("/books/99")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Book 99 not found"));
    }

    @Test
    void invalidFieldsGive400WithDetails() throws Exception {
        send("/books", "{\"title\":\" \"}").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.title").value("title is required"))
                .andExpect(jsonPath("$.fieldErrors.author").value("author is required"));
    }

    @Test
    void springErrorsUseTheSameShape() throws Exception {
        send("/books", "{bad").andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400));
        mvc.perform(get("/books/abc")).andExpect(status().isBadRequest());
        mvc.perform(delete("/books")).andExpect(status().isMethodNotAllowed());
        mvc.perform(get("/nothing")).andExpect(status().isNotFound());
    }

    @Test
    void libraryRulesGive409() throws Exception {
        add("One").andExpect(status().isCreated());
        add("one").andExpect(status().isConflict());
        add("Two").andExpect(status().isCreated());
        add("Three").andExpect(status().isCreated());
        add("Four").andExpect(status().isConflict()); // library full

        send("/books/1/return", "").andExpect(status().isConflict());
        send("/books/1/borrow", "{\"memberName\":\"Anu\"}").andExpect(status().isOk());
        send("/books/1/borrow", "{\"memberName\":\"Ravi\"}").andExpect(status().isConflict());
        send("/books/2/borrow", "{\"memberName\":\" anu \"}").andExpect(status().isConflict()); // limit
    }

    @Test
    void unexpectedErrorHidesDetails() throws Exception {
        doThrow(new IllegalStateException("secret detail")).when(service).all();
        mvc.perform(get("/books")).andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("Something went wrong"));
    }
}
