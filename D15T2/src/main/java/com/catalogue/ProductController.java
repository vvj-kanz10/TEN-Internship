package com.catalogue;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    private static final Logger log = LoggerFactory.getLogger(ProductController.class);
    private final ProductStore store;

    public ProductController(ProductStore store) {
        this.store = store;
    }

    @GetMapping
    public List<Product> list(@RequestParam(defaultValue = "0") int page,
                              @RequestParam(defaultValue = "20") int size) {
        return store.page(page, size);
    }

    @GetMapping("/{sku}")
    public Product one(@PathVariable String sku) {
        return store.find(sku);
    }

    @PostMapping
    public ResponseEntity<Product> create(@Valid @RequestBody ProductRequest r) {
        Product saved = store.add(new Product(r.sku(), r.name().strip(), r.price(), r.stock()));
        log.info("Created product {}", saved.sku());
        return ResponseEntity.created(URI.create("/api/products/" + saved.sku())).body(saved);
    }
}
