package com.harithasewana.inventory.controller;

import com.harithasewana.inventory.dto.request.InventoryRequest;
import com.harithasewana.inventory.dto.request.StockRequest;
import com.harithasewana.inventory.dto.response.InventoryResponse;
import com.harithasewana.inventory.service.InventoryService;
import jakarta.validation.Valid;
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

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InventoryResponse createInventory(
            @Valid @RequestBody InventoryRequest request) {

        return inventoryService.createInventory(
                request.getProductId(),
                request.getInitialQuantity(),
                request.getReorderLevel()
        );
    }

    @GetMapping("/{productId}")
    public InventoryResponse getInventory(
            @PathVariable Long productId) {

        return inventoryService.getInventory(productId);
    }

    @GetMapping
    public List<InventoryResponse> getAllInventory() {
        return inventoryService.getAllInventory();
    }

    @PostMapping("/{productId}/add-stock")
    public InventoryResponse addStock(
            @PathVariable Long productId,
            @Valid @RequestBody StockRequest request) {

        return inventoryService.addStock(
                productId, request.getQuantity()
        );
    }

    @PostMapping("/{productId}/reserve")
    public InventoryResponse reserveStock(
            @PathVariable Long productId,
            @Valid @RequestBody StockRequest request) {

        return inventoryService.reserveStock(
                productId, request.getQuantity()
        );
    }

    @PostMapping("/{productId}/release")
    public InventoryResponse releaseStock(
            @PathVariable Long productId,
            @Valid @RequestBody StockRequest request) {

        return inventoryService.releaseStock(
                productId, request.getQuantity()
        );
    }

    @PostMapping("/{productId}/confirm")
    public InventoryResponse confirmReservation(
            @PathVariable Long productId,
            @Valid @RequestBody StockRequest request) {

        return inventoryService.confirmReservation(
                productId, request.getQuantity()
        );
    }

    @GetMapping("/low-stock")
    public List<InventoryResponse> getLowStockInventory() {
        return inventoryService.getLowStockInventory();
    }
}
