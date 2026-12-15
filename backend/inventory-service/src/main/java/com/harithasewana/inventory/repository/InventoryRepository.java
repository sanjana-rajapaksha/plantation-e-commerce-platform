package com.harithasewana.inventory.repository;

import com.harithasewana.inventory.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    // Find inventory using the Catalog Service product ID
    Optional<Inventory> findByProductId(Long productId);

    // Check whether inventory already exists for a product
    boolean existsByProductId(Long productId);

    // Find products whose available stock is at or below their reorder level
    List<Inventory> findAllByOrderByIdAsc();
}

