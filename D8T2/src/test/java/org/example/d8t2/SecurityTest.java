package org.example.d8t2;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:d8t2test",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "app.jwt.secret=test-only-secret-that-is-long-enough-123",
        "app.librarian.password=test-librarian-pass"
})
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class SecurityTest {

    private static final String BOOK =
            "{\"isbn\":\"111\",\"title\":\"Effective Java\",\"author\":\"Joshua Bloch\",\"copies\":2}";

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    private String librarian;
    private String anu;

    @BeforeEach
    void logIn() throws Exception {
        librarian = login("librarian", "test-librarian-pass");
        register("anu");
        anu = login("anu", "password123");
    }

    private static MockHttpServletRequestBuilder body(MockHttpServletRequestBuilder request, String content) {
        return request.contentType(MediaType.APPLICATION_JSON).content(content);
    }

    private static String credentials(String user, String password) {
        return "{\"username\":\"" + user + "\",\"password\":\"" + password + "\"}";
    }

    private void register(String user) throws Exception {
        mvc.perform(body(post("/auth/register"), credentials(user, "password123")))
                .andExpect(status().isCreated());
    }

    private String login(String user, String password) throws Exception {
        String response = mvc.perform(body(post("/auth/login"), credentials(user, password)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + json.readTree(response).get("token").asText();
    }

    private long createId(MockHttpServletRequestBuilder request, String token) throws Exception {
        String response = mvc.perform(request.header("Authorization", token))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(response).get("id").asLong();
    }

    @Test
    void noTokenIsUnauthorized() throws Exception {
        mvc.perform(get("/books/available")).andExpect(status().isUnauthorized());
    }

    @Test
    void tamperedTokenIsUnauthorized() throws Exception {
        mvc.perform(get("/books/available").header("Authorization", anu + "x"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void wrongPasswordIsUnauthorized() throws Exception {
        mvc.perform(body(post("/auth/login"), credentials("anu", "wrongpass1")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void duplicateUsernameIsConflictEvenInCapitals() throws Exception {
        mvc.perform(body(post("/auth/register"), credentials("ANU", "password123")))
                .andExpect(status().isConflict());
    }

    @Test
    void shortPasswordIsRejected() throws Exception {
        mvc.perform(body(post("/auth/register"), credentials("ravi", "short")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void memberCannotAddBooksOrSeeOverdue() throws Exception {
        mvc.perform(body(post("/books"), BOOK).header("Authorization", anu))
                .andExpect(status().isForbidden());
        mvc.perform(get("/loans/overdue").header("Authorization", anu))
                .andExpect(status().isForbidden());
    }

    @Test
    void librarianCanSeeOverdueButCannotBorrow() throws Exception {
        long book = createId(body(post("/books"), BOOK), librarian);

        mvc.perform(get("/loans/overdue").header("Authorization", librarian))
                .andExpect(status().isOk());
        mvc.perform(post("/books/" + book + "/loans").header("Authorization", librarian))
                .andExpect(status().isForbidden());
    }

    @Test
    void onlyTheBorrowerOrLibrarianCanReturn() throws Exception {
        long book = createId(body(post("/books"), BOOK), librarian);
        long first = createId(post("/books/" + book + "/loans"), anu);
        long second = createId(post("/books/" + book + "/loans"), anu);
        register("ravi");
        String ravi = login("ravi", "password123");

        mvc.perform(post("/loans/" + first + "/return").header("Authorization", ravi))
                .andExpect(status().isForbidden());
        mvc.perform(post("/loans/" + first + "/return").header("Authorization", anu))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.memberName").value("anu"));
        mvc.perform(post("/loans/" + second + "/return").header("Authorization", librarian))
                .andExpect(status().isOk());
    }
}
