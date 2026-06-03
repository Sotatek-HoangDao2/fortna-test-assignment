package com.sotatek.warehouse.interfaces.rest.dto;

import com.sotatek.warehouse.domain.model.Inventory;

public record InventoryResponse(
    String sku,
    long totalStock,
    long availableStock,
    long reservedStock
) {
    public static InventoryResponse from(Inventory i) {
        return new InventoryResponse(i.getSku(), i.getTotalStock(),
            i.getAvailableStock(), i.getReservedStock());
    }
}
