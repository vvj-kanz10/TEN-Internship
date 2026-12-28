package com.delivery;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    public record NewOrder(
            @NotBlank @Pattern(regexp = "[A-Za-z0-9-]{1,30}", message = "use letters, digits and -") String id,
            @NotBlank @Size(max = 60) String customer,
            @NotNull @DecimalMin("0.01") @Digits(integer = 6, fraction = 2) BigDecimal amount) { }

    public record StatusChange(@NotNull Status status) { }

    private final OrderService service;

    public OrderController(OrderService service) {
        this.service = service;
    }

    @GetMapping("/{id}")
    public Order get(@PathVariable String id) {
        return service.get(id);
    }

    @PostMapping
    public ResponseEntity<Order> create(@Valid @RequestBody NewOrder body) {
        Order order = service.create(body.id(), body.customer(), body.amount());
        return ResponseEntity.created(URI.create("/api/orders/" + order.id())).body(order);
    }

    @PatchMapping("/{id}/status")
    public Order move(@PathVariable String id, @Valid @RequestBody StatusChange body) {
        return service.move(id, body.status());
    }
}
