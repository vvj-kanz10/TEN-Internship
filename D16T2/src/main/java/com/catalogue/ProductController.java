package com.catalogue;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    public record ProductRequest(
            @NotBlank @Size(max = 30) String sku,
            @NotBlank @Size(max = 120) String name,
            @NotNull @DecimalMin("0.01") @Digits(integer = 7, fraction = 2) BigDecimal price,
            @Min(0) int stock) { }

    private final ProductRepository products;

    public ProductController(ProductRepository products) {
        this.products = products;
    }

    @GetMapping
    public List<Product> list(@RequestParam(defaultValue = "0") int page,
                              @RequestParam(defaultValue = "20") int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "page >= 0 and size 1 to 100");
        }
        return products.findAll(PageRequest.of(page, size, Sort.by("id"))).getContent();
    }

    @GetMapping("/{sku}")
    public Product one(@PathVariable String sku) {
        return find(sku);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Product create(@Valid @RequestBody ProductRequest r) {
        if (products.existsBySku(r.sku())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "sku already exists");
        }
        return products.save(new Product(r.sku(), r.name().strip(), r.price(), r.stock()));
    }

    @DeleteMapping("/{sku}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String sku) {
        products.delete(find(sku));
    }

    private Product find(String sku) {
        return products.findBySku(sku)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No such product"));
    }
}
