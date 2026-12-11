package com.example.d3t1.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.d3t1.entity.Student;
import com.example.d3t1.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private StudentRepository repository;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
    }

    private static final String VALID_JSON =
            "{\"name\":\"Anu Menon\",\"email\":\"anu@example.com\",\"department\":\"CSE\",\"cgpa\":9.5}";

    @Test
    void createStudent_withValidData_returns201() throws Exception {
        mockMvc.perform(post("/students").contentType(MediaType.APPLICATION_JSON).content(VALID_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name", is("Anu Menon")));
    }

    @Test
    void createStudent_withBlankName_returns400() throws Exception {
        String json = "{\"name\":\"\",\"email\":\"anu@example.com\",\"department\":\"CSE\",\"cgpa\":9.5}";
        mockMvc.perform(post("/students").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createStudent_withBadEmail_returns400() throws Exception {
        String json = "{\"name\":\"Anu\",\"email\":\"not-an-email\",\"department\":\"CSE\",\"cgpa\":9.5}";
        mockMvc.perform(post("/students").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createStudent_withCgpaOutOfRange_returns400() throws Exception {
        String json = "{\"name\":\"Anu\",\"email\":\"anu@example.com\",\"department\":\"CSE\",\"cgpa\":11}";
        mockMvc.perform(post("/students").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createStudent_withDuplicateEmail_returns409() throws Exception {
        mockMvc.perform(post("/students").contentType(MediaType.APPLICATION_JSON).content(VALID_JSON))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/students").contentType(MediaType.APPLICATION_JSON).content(VALID_JSON))
                .andExpect(status().isConflict());
    }

    @Test
    void getById_whenMissing_returns404() throws Exception {
        mockMvc.perform(get("/students/9999")).andExpect(status().isNotFound());
    }

    @Test
    void getTop_usesCustomJpqlQuery() throws Exception {
        repository.save(new Student("Anu Menon", "anu@example.com", "CSE", 9.5));
        repository.save(new Student("Bharat Nair", "bharat@example.com", "CSE", 8.0));

        mockMvc.perform(get("/students/top").param("minCgpa", "9.0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name", is("Anu Menon")));
    }

    @Test
    void getTop_withInvalidCgpa_returns400() throws Exception {
        mockMvc.perform(get("/students/top").param("minCgpa", "42")).andExpect(status().isBadRequest());
    }

    @Test
    void search_withoutName_returns400() throws Exception {
        mockMvc.perform(get("/students/search")).andExpect(status().isBadRequest());
    }

    @Test
    void search_findsByPartOfName() throws Exception {
        repository.save(new Student("Anu Menon", "anu@example.com", "CSE", 9.5));

        mockMvc.perform(get("/students/search").param("name", "menon"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }
}
