import java.util.*;

public class Repository<T extends Comparable<T>> {

    // Map: look up an item fast by its ID
    private final Map<Integer, T> byId = new HashMap<>();

    // Set: makes sure no duplicate items get in
    private final Set<T> unique = new HashSet<>();

    // Sorted List: always kept in order
    private final List<T> sorted = new ArrayList<>();

    public void add(int id, T item) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID must be a positive number, but got: " + id);
        }
        if (item == null) {
            throw new IllegalArgumentException("Item cannot be empty (null).");
        }
        if (byId.containsKey(id)) {
            throw new IllegalArgumentException("An item with ID " + id + " already exists.");
        }
        if (!unique.add(item)) {
            throw new IllegalArgumentException("Duplicate item not allowed: " + item);
        }

        byId.put(id, item);
        sorted.add(item);
        Collections.sort(sorted);
    }

    public T findById(int id) {
        T item = byId.get(id);
        if (item == null) {
            throw new NoSuchElementException("No item found with ID " + id);
        }
        return item;
    }

    public boolean remove(int id) {
        T item = byId.remove(id);
        if (item == null) {
            return false;
        }
        unique.remove(item);
        sorted.remove(item);
        return true;
    }

    public List<T> getAllSorted() {
        return Collections.unmodifiableList(sorted);
    }

    public int size() {
        return byId.size();
    }
}