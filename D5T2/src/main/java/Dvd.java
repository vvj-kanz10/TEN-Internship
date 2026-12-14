public class Dvd extends LibraryItem {
    public Dvd(String id, String title) {
        super(id, title);
    }

    @Override
    protected int feePerDay() { return 5; }
}
