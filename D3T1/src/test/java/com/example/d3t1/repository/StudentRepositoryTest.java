package com.example.d3t1.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.d3t1.entity.Student;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class StudentRepositoryTest {

    @Autowired
    private StudentRepository repository;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
        repository.save(new Student("Anu Menon", "anu@example.com", "CSE", 9.5));
        repository.save(new Student("Bharat Nair", "bharat@example.com", "CSE", 8.0));
        repository.save(new Student("Chitra Das", "chitra@example.com", "ECE", 9.1));
    }

    @Test
    void findByDepartment_isCaseInsensitiveAndSortedByName() {
        List<Student> result = repository.findByDepartmentIgnoreCaseSorted("cse");

        assertThat(result).extracting(Student::getName).containsExactly("Anu Menon", "Bharat Nair");
    }

    @Test
    void findTopStudents_returnsOnlyAboveThresholdHighestFirst() {
        List<Student> result = repository.findTopStudents(9.0);

        assertThat(result).extracting(Student::getName).containsExactly("Anu Menon", "Chitra Das");
    }

    @Test
    void searchByName_matchesPartOfNameIgnoringCase() {
        assertThat(repository.searchByName("NAIR")).extracting(Student::getName).containsExactly("Bharat Nair");
        assertThat(repository.searchByName("zzz")).isEmpty();
    }

    @Test
    void averageCgpaByDepartment_calculatesAverage() {
        assertThat(repository.averageCgpaByDepartment("CSE")).isEqualTo(8.75);
        assertThat(repository.averageCgpaByDepartment("MECH")).isNull();
    }

    @Test
    void existsByEmail_worksForExistingAndMissingEmail() {
        assertThat(repository.existsByEmail("anu@example.com")).isTrue();
        assertThat(repository.existsByEmail("nobody@example.com")).isFalse();
    }
}
