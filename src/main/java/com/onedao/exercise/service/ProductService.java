package com.onedao.exercise.service;

import com.onedao.exercise.dto.ProductRequest;
import com.onedao.exercise.exception.ApiException;
import com.onedao.exercise.model.Product;
import com.onedao.exercise.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {
    private final ProductRepository repo;

    public ProductService(ProductRepository repo) { this.repo = repo; }

    @Transactional(readOnly = true)
    public Page<Product> list(String search, Pageable pageable) {
        return (search == null || search.isBlank()) ? repo.findAll(pageable)
                : repo.findByNameContainingIgnoreCase(search.trim(), pageable);
    }

    @Transactional(readOnly = true)
    public Product get(Long id) {
        return repo.findById(id).orElseThrow(() -> ApiException.notFound("Product " + id + " not found"));
    }

    @Transactional
    public Product create(ProductRequest r, String username) {
        Product p = new Product();
        apply(p, r);
        p.setCreatedBy(username);
        return repo.save(p);
    }

    @Transactional
    public Product update(Long id, ProductRequest r) {
        Product p = get(id);
        apply(p, r);
        return repo.save(p);
    }

    @Transactional
    public void delete(Long id) {
        repo.delete(get(id));
    }

    private static void apply(Product p, ProductRequest r) {
        p.setName(r.name().trim());
        p.setDescription(r.description() == null ? null : r.description().trim());
        p.setPrice(r.price());
        p.setQuantity(r.quantity());
    }
}
