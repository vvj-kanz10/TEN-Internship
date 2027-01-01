package com.attendance;

public class StudentNotFoundException extends RuntimeException {
    public StudentNotFoundException(String id) {
        super("No such student: " + id);
    }
}
