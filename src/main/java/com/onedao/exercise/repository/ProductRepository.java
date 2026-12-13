package com.onedao.exercise.repository;

import com.onedao.exercise.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;

public interface ProductRepository extends JpaRepository<Product, Long> {
    Page<Product> findByNameContainingIgnoreCase(String name, Pageable pageable);

    long countByCreatedBy(String createdBy);

    @Query("select coalesce(sum(p.quantity), 0) from Product p")
    long totalStock();

    @Query("select coalesce(sum(p.price * p.quantity), 0) from Product p")
    BigDecimal inventoryValue();
}
