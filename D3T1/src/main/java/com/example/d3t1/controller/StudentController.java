package com.example.d3t1.controller;

import com.example.d3t1.entity.Student;
import com.example.d3t1.repository.StudentRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/students")
public class StudentController {

    private final StudentRepository repository;

    public StudentController(StudentRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Student create(@Valid @RequestBody Student student) {
        if (repository.existsByEmail(student.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A student with this email already exists");
        }
        student.setId(null); // never let the client choose the id
        return repository.save(student);
    }

    @GetMapping
    public List<Student> getAll() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public Student getById(@PathVariable Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student " + id + " not found"));
    }

    @GetMapping("/department/{department}")
    public List<Student> getByDepartment(@PathVariable @NotBlank String department) {
        return repository.findByDepartmentIgnoreCaseSorted(department);
    }

    @GetMapping("/top")
    public List<Student> getTop(
            @RequestParam(defaultValue = "9.0") @DecimalMin("0.0") @DecimalMax("10.0") double minCgpa) {
        return repository.findTopStudents(minCgpa);
    }

    @GetMapping("/search")
    public List<Student> search(@RequestParam @NotBlank String name) {
        return repository.searchByName(name);
    }

    @GetMapping("/department/{department}/average-cgpa")
    public Map<String, Object> averageCgpa(@PathVariable @NotBlank String department) {
        Double avg = repository.averageCgpaByDepartment(department);
        if (avg == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No students in department " + department);
        }
        return Map.of("department", department, "averageCgpa", avg);
    }
}
