package org.example.d7t1;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// The URL is fixed here so tests never touch a real database, even if DB_URL is set.
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:test", "spring.datasource.username=sa",
        "spring.datasource.password=", "spring.jpa.hibernate.ddl-auto=create-drop",
        "library.loan-days=14"})
@AutoConfigureMockMvc
class LibraryApiTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired BookRepository books;
    @Autowired LoanRepository loans;

    @BeforeEach
    void clean() {
        loans.deleteAll();
        books.deleteAll();
    }

    private ResultActions send(String url, String body) throws Exception {
        return mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private long addBook(String isbn, String title, int copies) throws Exception {
        String body = """
                {"isbn":"%s","title":"%s","author":"Joshua Bloch","copies":%d}
                """.formatted(isbn, title, copies);
        String reply = send("/books", body).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(reply).get("id").asLong();
    }

    @Test
    void borrowReturnAndAvailability() throws Exception {
        long id = addBook("111", "Effective Java", 1);
        String loan = send("/books/" + id + "/loans", "{\"memberName\":\"Anu\"}")
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long loanId = json.readTree(loan).get("id").asLong();

        send("/books/" + id + "/loans", "{\"memberName\":\"Ravi\"}").andExpect(status().isConflict());
        mvc.perform(get("/books/available")).andExpect(jsonPath("$.length()").value(0));

        send("/loans/" + loanId + "/return", "").andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Effective Java"));
        send("/loans/" + loanId + "/return", "").andExpect(status().isConflict());
        mvc.perform(get("/books/available")).andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void searchIgnoresCaseAndTreatsWildcardsAsText() throws Exception {
        addBook("111", "Effective Java", 1);
        mvc.perform(get("/books/search").param("q", "JAVA")).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/books/search").param("q", "%")).andExpect(jsonPath("$.length()").value(0));
        mvc.perform(get("/books/search").param("q", " ")).andExpect(status().isBadRequest());
    }

    @Test
    void overdueListsOnlyLateUnreturnedLoans() throws Exception {
        Book book = books.save(new Book("222", "Clean Code", "Robert Martin", 3));
        loans.save(new Loan(book, "Late", LocalDate.now().minusDays(1)));
        loans.save(new Loan(book, "DueToday", LocalDate.now()));
        mvc.perform(get("/loans/overdue"))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].memberName").value("Late"));
    }

    @Test
    void badInputIsRejected() throws Exception {
        addBook("111", "Effective Java", 1);
        send("/books", "{\"isbn\":\"111\",\"title\":\"x\",\"author\":\"y\",\"copies\":1}")
                .andExpect(status().isConflict());
        send("/books", "{\"isbn\":\"3\",\"title\":\"\",\"author\":\"y\",\"copies\":0}")
                .andExpect(status().isBadRequest());
        send("/books", "{broken").andExpect(status().isBadRequest());
        mvc.perform(get("/books/abc")).andExpect(status().isBadRequest());
        mvc.perform(get("/books/999999")).andExpect(status().isNotFound());
        send("/loans/999999/return", "").andExpect(status().isNotFound());
    }
}
