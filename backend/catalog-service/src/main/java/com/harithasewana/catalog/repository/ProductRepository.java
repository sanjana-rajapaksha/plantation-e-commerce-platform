package com.harithasewana.catalog.repository;

import com.harithasewana.catalog.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends
        JpaRepository<Product, Long>,
        JpaSpecificationExecutor<Product> {   //allows us to build database queries dynamically based on the filters supplied by the customer
                                              //GET /api/v1/products?search=pothos&minPrice=500&maxPrice=2000
                                              //The backend can construct the appropriate database query automatically
    // Find product using SKU
    Optional<Product> findBySku(String sku);

    // Check whether SKU already exists
    boolean existsBySku(String sku);

    // Get all active products
    List<Product> findByActiveTrue();

    // Find active product using ID
    Optional<Product> findByIdAndActiveTrue(Long id);
}
