import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

/** Generic in-memory store: works for any type T with an id of type K. */
public class Repository<K, T> {
    private final Map<K, T> store = new LinkedHashMap<>();
    private final Function<T, K> idOf;

    public Repository(Function<T, K> idOf) {
        this.idOf = Objects.requireNonNull(idOf);
    }

    public void save(T item) {
        if (item == null) throw new IllegalArgumentException("item cannot be null");
        K id = idOf.apply(item);
        if (store.putIfAbsent(id, item) != null) {
            throw new IllegalArgumentException("Duplicate id: " + id);
        }
    }

    public Optional<T> findById(K id) {
        return Optional.ofNullable(store.get(id));
    }

    public boolean delete(K id) {
        return store.remove(id) != null;
    }

    public List<T> findAllSorted(Comparator<? super T> order) {
        List<T> all = new ArrayList<>(store.values());
        all.sort(order);
        return all;
    }

    public int size() {
        return store.size();
    }
}
