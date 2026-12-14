import java.util.LinkedHashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Business logic. Failures are logged and reported instead of crashing the program. */
public class LibraryService {
    private static final Logger LOG = Logger.getLogger(LibraryService.class.getName());
    private final Map<String, LibraryItem> items = new LinkedHashMap<>();

    public void add(LibraryItem item) {
        if (items.putIfAbsent(item.getId(), item) != null) {
            throw new IllegalArgumentException("Duplicate id: " + item.getId());
        }
    }

    public boolean borrow(String id) {
        try {
            find(id).borrow();
            return true;
        } catch (IllegalArgumentException | IllegalStateException e) {
            LOG.log(Level.WARNING, "Borrow failed: {0}", e.getMessage());
            return false;
        }
    }

    /** Returns the late fee in rupees, or -1 if the return failed. */
    public int giveBack(String id, int daysLate) {
        try {
            LibraryItem item = find(id);
            int fee = item.lateFee(daysLate); // check the input before changing anything
            item.giveBack();
            return fee;
        } catch (IllegalArgumentException | IllegalStateException | ArithmeticException e) {
            LOG.log(Level.WARNING, "Return failed: {0}", e.getMessage());
            return -1;
        }
    }

    private LibraryItem find(String id) {
        LibraryItem item = items.get(id);
        if (item == null) {
            throw new IllegalArgumentException("No item with id " + id);
        }
        return item;
    }
}
