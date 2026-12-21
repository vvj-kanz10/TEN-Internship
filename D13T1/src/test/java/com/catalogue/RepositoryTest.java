package com.catalogue;

import static org.junit.jupiter.api.Assertions.*;

import com.catalogue.model.Product;
import com.catalogue.repo.InMemoryProductRepository;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class RepositoryTest {
    private Product p(String id, String cat) { return new Product(id, "Item " + id, cat, BigDecimal.TEN, 1); }

    @Test void addAndFind() {
        var repo = new InMemoryProductRepository();
        repo.add(p("A", "Home"));
        assertEquals(1, repo.size());
        assertTrue(repo.findById("A").isPresent());
        assertTrue(repo.findById(" A ").isPresent());
    }

    @Test void missingIdAndNullIdReturnEmpty() {
        var repo = new InMemoryProductRepository();
        assertTrue(repo.findById("nope").isEmpty());
        assertTrue(repo.findById(null).isEmpty());
    }

    @Test void duplicateIdIsRejected() {
        var repo = new InMemoryProductRepository();
        repo.add(p("A", "Home"));
        assertThrows(IllegalStateException.class, () -> repo.add(p("A", "Toys")));
        assertEquals(1, repo.size());
    }

    @Test void nullProductIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new InMemoryProductRepository().add(null));
    }

    @Test void categoryLookupIsCaseInsensitive() {
        var repo = new InMemoryProductRepository();
        repo.add(p("A", "Home"));
        repo.add(p("B", "HOME"));
        repo.add(p("C", "Toys"));
        assertEquals(2, repo.findByCategory("home").size());
        assertTrue(repo.findByCategory("nothing").isEmpty());
        assertTrue(repo.findByCategory(null).isEmpty());
    }

    @Test void returnedListsCannotBeModified() {
        var repo = new InMemoryProductRepository();
        repo.add(p("A", "Home"));
        assertThrows(UnsupportedOperationException.class, () -> repo.findByCategory("home").clear());
        assertThrows(UnsupportedOperationException.class, () -> repo.findAll().clear());
    }
}
