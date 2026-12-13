package com.onedao.exercise.controller;

import com.onedao.exercise.dto.ProductRequest;
import com.onedao.exercise.model.Product;
import com.onedao.exercise.service.ProductService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@RequestMapping("/api/products")
@Validated
public class ProductController {
    private static final Set<String> SORTABLE = Set.of("id", "name", "price", "quantity", "createdAt");
    private final ProductService service;

    public ProductController(ProductService service) { this.service = service; }

    @GetMapping
    public Page<Product> list(@RequestParam(required = false) String search,
                              @RequestParam(defaultValue = "0") @Min(0) int page,
                              @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size,
                              @RequestParam(defaultValue = "id") String sort) {
        String field = SORTABLE.contains(sort) ? sort : "id";
        return service.list(search, PageRequest.of(page, size, Sort.by(field)));
    }

    @GetMapping("/{id}")
    public Product get(@PathVariable @Min(1) Long id) { return service.get(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Product create(@Valid @RequestBody ProductRequest req, Authentication a) {
        return service.create(req, a.getName());
    }

    @PutMapping("/{id}")
    public Product update(@PathVariable @Min(1) Long id, @Valid @RequestBody ProductRequest req) {
        return service.update(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable @Min(1) Long id) { service.delete(id); }
}
