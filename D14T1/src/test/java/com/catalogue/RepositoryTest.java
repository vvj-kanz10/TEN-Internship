package com.catalogue;

import static org.junit.jupiter.api.Assertions.*;

import com.catalogue.model.Product;
import com.catalogue.repo.Identifiable;
import com.catalogue.repo.InMemoryProductRepository;
import com.catalogue.repo.InMemoryRepository;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import org.junit.jupiter.api.Test;

class RepositoryTest {
    private final InMemoryProductRepository repo = new InMemoryProductRepository();

    private static Product product(String id, String category, String price) {
        return new Product(id, "Item " + id, category, new BigDecimal(price), 1);
    }

    record Tag(Integer id) implements Identifiable<Integer> {
        @Override public Integer getId() { return id; }
    }

    @Test void genericRepositoryWorksForOtherTypes() {
        InMemoryRepository<Integer, Tag> tags = new InMemoryRepository<>();
        tags.add(new Tag(2));
        tags.add(new Tag(1));
        assertEquals(List.of(new Tag(1), new Tag(2)), tags.findAll());
    }

    @Test void rejectsDuplicateAndNull() {
        repo.add(product("A", "Home", "1"));
        assertThrows(IllegalStateException.class, () -> repo.add(product("A", "Toys", "2")));
        assertThrows(NullPointerException.class, () -> repo.add(null));
        assertEquals(List.of("Home"), List.copyOf(repo.categories()));
    }

    @Test void categoriesAreSortedAndCaseInsensitive() {
        repo.add(product("1", "Toys", "1"));
        repo.add(product("2", "Books", "1"));
        repo.add(product("3", "toys", "1"));
        assertEquals(List.of("Books", "Toys"), List.copyOf(repo.categories()));
        assertEquals(2, repo.findByCategory(" TOYS ").size());
    }

    @Test void sortedListUsesGivenOrder() {
        repo.add(product("1", "Home", "30"));
        repo.add(product("2", "Home", "10"));
        List<Product> sorted = repo.findAllSorted(Comparator.comparing(Product::getPrice));
        assertEquals("2", sorted.get(0).getId());
    }

    @Test void removeCleansTheCategoryIndex() {
        repo.add(product("1", "Home", "1"));
        assertTrue(repo.remove("1"));
        assertFalse(repo.remove("1"));
        assertFalse(repo.remove(null));
        assertTrue(repo.categories().isEmpty());
        assertTrue(repo.findByCategory("Home").isEmpty());
    }

    @Test void nullLookupsAreSafeAndListsReadOnly() {
        assertTrue(repo.findById(null).isEmpty());
        assertTrue(repo.findByCategory(null).isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> repo.findAll().add(product("x", "Home", "1")));
    }
}
