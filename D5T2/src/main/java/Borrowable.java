/** Anything that can be lent out and returned. */
public interface Borrowable {
    void borrow();
    void giveBack();
    boolean isAvailable();
}
