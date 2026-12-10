package org.example.d2t2;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public class Book {

    private int id;

    @NotBlank(message = "Title cannot be empty.")
    private String title;

    @NotBlank(message = "Author cannot be empty.")
    private String author;

    @Positive(message = "Price must be greater than 0.")
    private double price;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
}