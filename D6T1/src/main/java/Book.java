public record Book(String isbn, String title, String author, int year) {
    public Book {
        if (isbn == null || isbn.isBlank()) throw new IllegalArgumentException("isbn cannot be empty");
        if (title == null || title.isBlank()) throw new IllegalArgumentException("title cannot be empty");
        if (author == null || author.isBlank()) throw new IllegalArgumentException("author cannot be empty");
        if (year < 1450 || year > 2100) throw new IllegalArgumentException("year must be between 1450 and 2100");
    }
}
