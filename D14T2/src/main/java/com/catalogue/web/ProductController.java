package com.catalogue.web;

import com.catalogue.model.Product;
import com.catalogue.service.CatalogueService;
import com.catalogue.service.PageResult;
import com.catalogue.service.SearchQuery;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.net.URI;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    private final CatalogueService service;

    public ProductController(CatalogueService service) {
        this.service = service;
    }

    @GetMapping
    public PageResult search(@RequestParam(required = false) String category,
                             @RequestParam(required = false) String q,
                             @RequestParam(required = false) BigDecimal minPrice,
                             @RequestParam(required = false) BigDecimal maxPrice,
                             @RequestParam(defaultValue = "id") String sort,
                             @RequestParam(defaultValue = "0") int page,
                             @RequestParam(defaultValue = "20") int size) {
        return service.search(new SearchQuery(category, q, minPrice, maxPrice, sort, page, size));
    }

    @GetMapping("/{id}")
    public Product one(@PathVariable String id) {
        return service.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No product with that id"));
    }

    @PostMapping
    public ResponseEntity<Product> create(@Valid @RequestBody ProductRequest request) {
        Product product = request.toProduct();
        if (!service.add(product)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Product id already exists");
        }
        return ResponseEntity.created(URI.create("/api/products/" + product.id())).body(product);
    }
}
