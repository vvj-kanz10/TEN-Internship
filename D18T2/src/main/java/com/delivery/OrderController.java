package com.delivery;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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

    @GetMapping
    public OrderService.Page search(
            @RequestParam(required = false) Status status,
            @RequestParam(required = false) @Size(max = 60) String customer,
            @RequestParam(required = false) @DecimalMin("0") BigDecimal minAmount,
            @RequestParam(required = false) @DecimalMin("0") BigDecimal maxAmount,
            @RequestParam(defaultValue = "id") @Pattern(regexp = "id|amount") String sort,
            @RequestParam(defaultValue = "asc") @Pattern(regexp = "asc|desc") String direction,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return service.search(status, customer, minAmount, maxAmount, sort, direction, page, size);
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
