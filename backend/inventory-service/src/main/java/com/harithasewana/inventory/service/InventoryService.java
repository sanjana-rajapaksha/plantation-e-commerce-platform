package com.harithasewana.inventory.service;

import com.harithasewana.inventory.dto.response.InventoryResponse;
import com.harithasewana.inventory.entity.Inventory;
import com.harithasewana.inventory.mapper.InventoryMapper;
import com.harithasewana.inventory.repository.InventoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final InventoryMapper inventoryMapper;

    public InventoryService(
            InventoryRepository inventoryRepository,
            InventoryMapper inventoryMapper) {
        this.inventoryRepository = inventoryRepository;
        this.inventoryMapper = inventoryMapper;
    }

    @Transactional
    public InventoryResponse createInventory(
            Long productId,
            Integer initialQuantity,
            Integer reorderLevel) {

        if (inventoryRepository.existsByProductId(productId)) {
            throw new IllegalArgumentException(
                    "Inventory already exists for product: " + productId
            );
        }

        if (initialQuantity < 0 || reorderLevel < 0) {
            throw new IllegalArgumentException(
                    "Quantities cannot be negative"
            );
        }

        Inventory inventory = new Inventory();
        inventory.setProductId(productId);
        inventory.setTotalQuantity(initialQuantity);
        inventory.setReservedQuantity(0);
        inventory.setReorderLevel(reorderLevel);

        Inventory savedInventory = inventoryRepository.save(inventory);

        return inventoryMapper.toResponse(savedInventory);
    }

    public InventoryResponse getInventory(Long productId) {

        Inventory inventory = inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Inventory not found for product: " + productId
                ));

        return inventoryMapper.toResponse(inventory);
    }

    public List<InventoryResponse> getAllInventory() {

        return inventoryRepository.findAll()
                .stream()
                .map(inventoryMapper::toResponse)
                .toList();
    }

    @Transactional
    public InventoryResponse addStock(Long productId, Integer quantity) {

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero"
            );
        }

        Inventory inventory = getInventoryEntity(productId);

        inventory.setTotalQuantity(
                inventory.getTotalQuantity() + quantity
        );

        Inventory savedInventory = inventoryRepository.save(inventory);

        return inventoryMapper.toResponse(savedInventory);
    }

    @Transactional
    public InventoryResponse reserveStock(Long productId, Integer quantity) {

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero"
            );
        }

        Inventory inventory = getInventoryEntity(productId);

        if (inventory.getAvailableQuantity() < quantity) {
            throw new IllegalArgumentException(
                    "Insufficient available stock"
            );
        }

        inventory.setReservedQuantity(
                inventory.getReservedQuantity() + quantity
        );

        Inventory savedInventory = inventoryRepository.save(inventory);

        return inventoryMapper.toResponse(savedInventory);
    }

    @Transactional
    public InventoryResponse releaseStock(Long productId, Integer quantity) {

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero"
            );
        }

        Inventory inventory = getInventoryEntity(productId);

        if (inventory.getReservedQuantity() < quantity) {
            throw new IllegalArgumentException(
                    "Reserved quantity is insufficient"
            );
        }

        inventory.setReservedQuantity(
                inventory.getReservedQuantity() - quantity
        );

        Inventory savedInventory = inventoryRepository.save(inventory);

        return inventoryMapper.toResponse(savedInventory);
    }

    @Transactional
    public InventoryResponse confirmReservation(
            Long productId, Integer quantity) {

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero"
            );
        }

        Inventory inventory = getInventoryEntity(productId);

        if (inventory.getReservedQuantity() < quantity) {
            throw new IllegalArgumentException(
                    "Reserved quantity is insufficient"
            );
        }

        inventory.setTotalQuantity(
                inventory.getTotalQuantity() - quantity
        );

        inventory.setReservedQuantity(
                inventory.getReservedQuantity() - quantity
        );

        Inventory savedInventory = inventoryRepository.save(inventory);

        return inventoryMapper.toResponse(savedInventory);
    }

    public List<InventoryResponse> getLowStockInventory() {

        return inventoryRepository.findAll()
                .stream()
                .filter(inventory ->
                        inventory.getAvailableQuantity()
                                <= inventory.getReorderLevel()
                )
                .map(inventoryMapper::toResponse)
                .toList();
    }

    private Inventory getInventoryEntity(Long productId) {

        return inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Inventory not found for product: " + productId
                ));
    }
}
