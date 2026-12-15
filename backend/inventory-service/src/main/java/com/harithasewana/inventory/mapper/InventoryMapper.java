package com.harithasewana.inventory.mapper;

import com.harithasewana.inventory.dto.response.InventoryResponse;
import com.harithasewana.inventory.entity.Inventory;
import org.springframework.stereotype.Component;

@Component
public class InventoryMapper {

    public InventoryResponse toResponse(Inventory inventory) {

        InventoryResponse response = new InventoryResponse();

        response.setId(inventory.getId());
        response.setProductId(inventory.getProductId());
        response.setTotalQuantity(inventory.getTotalQuantity());
        response.setReservedQuantity(inventory.getReservedQuantity());
        response.setAvailableQuantity(inventory.getAvailableQuantity());
        response.setReorderLevel(inventory.getReorderLevel());

        response.setLowStock(
                inventory.getAvailableQuantity()
                        <= inventory.getReorderLevel()
        );

        response.setCreatedAt(inventory.getCreatedAt());
        response.setUpdatedAt(inventory.getUpdatedAt());

        return response;
    }
}
