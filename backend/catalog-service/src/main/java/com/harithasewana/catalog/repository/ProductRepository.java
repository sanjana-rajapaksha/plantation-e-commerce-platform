package com.harithasewana.catalog.repository;

import com.harithasewana.catalog.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    // Find product using SKU
    Optional<Product> findBySku(String sku);

    // Check whether SKU already exists
    boolean existsBySku(String sku);

    // Get all active products
    List<Product> findByActiveTrue();

    // Find active product using ID
    Optional<Product> findByIdAndActiveTrue(Long id);
}
