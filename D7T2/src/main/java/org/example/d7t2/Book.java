package org.example.d7t2;

/** borrowedBy is null when the book is on the shelf. */
public record Book(long id, String title, String author, String borrowedBy) {
}
