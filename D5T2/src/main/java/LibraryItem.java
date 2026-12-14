/** Parent class for everything the library owns. Fields are private (encapsulation). */
public abstract class LibraryItem implements Borrowable {
    private final String id;
    private final String title;
    private boolean available = true;

    protected LibraryItem(String id, String title) {
        this.id = requireText(id, "id");
        this.title = requireText(title, "title");
    }

    protected static String requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " cannot be empty");
        }
        return value.strip();
    }

    /** Each item type has its own late fee rule (polymorphism). Fee is in rupees. */
    protected abstract int feePerDay();

    public int lateFee(int daysLate) {
        if (daysLate < 0) {
            throw new IllegalArgumentException("daysLate cannot be negative");
        }
        return Math.multiplyExact(daysLate, feePerDay());
    }

    @Override
    public void borrow() {
        if (!available) {
            throw new IllegalStateException(title + " is already borrowed");
        }
        available = false;
    }

    @Override
    public void giveBack() {
        if (available) {
            throw new IllegalStateException(title + " was not borrowed");
        }
        available = true;
    }

    @Override
    public boolean isAvailable() { return available; }

    public String getId() { return id; }
    public String getTitle() { return title; }
}
