package com.harithasewana.inventory.controller;

import com.harithasewana.inventory.entity.Inventory;
import com.harithasewana.inventory.service.InventoryService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    // Create inventory
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Inventory createInventory(
            @RequestParam Long productId,
            @RequestParam Integer initialQuantity,
            @RequestParam(defaultValue = "10") Integer reorderLevel) {

        return inventoryService.createInventory(
                productId, initialQuantity, reorderLevel
        );
    }

    // Get inventory by product ID
    @GetMapping("/{productId}")
    public Inventory getInventory(@PathVariable Long productId) {
        return inventoryService.getInventory(productId);
    }

    // Get all inventory
    @GetMapping
    public List<Inventory> getAllInventory() {
        return inventoryService.getAllInventory();
    }

    // Add stock
    @PostMapping("/{productId}/add-stock")
    public Inventory addStock(
            @PathVariable Long productId,
            @RequestParam Integer quantity) {

        return inventoryService.addStock(productId, quantity);
    }

    // Reserve stock
    @PostMapping("/{productId}/reserve")
    public Inventory reserveStock(
            @PathVariable Long productId,
            @RequestParam Integer quantity) {

        return inventoryService.reserveStock(productId, quantity);
    }

    // Release reserved stock
    @PostMapping("/{productId}/release")
    public Inventory releaseStock(
            @PathVariable Long productId,
            @RequestParam Integer quantity) {

        return inventoryService.releaseStock(productId, quantity);
    }

    // Confirm reservation
    @PostMapping("/{productId}/confirm")
    public Inventory confirmReservation(
            @PathVariable Long productId,
            @RequestParam Integer quantity) {

        return inventoryService.confirmReservation(productId, quantity);
    }

    // Get low-stock products
    @GetMapping("/low-stock")
    public List<Inventory> getLowStockInventory() {
        return inventoryService.getLowStockInventory();
    }
}

