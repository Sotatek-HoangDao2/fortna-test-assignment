package com.sotatek.warehouse.application.service;

import com.sotatek.warehouse.application.port.out.InventoryRepositoryPort;
import com.sotatek.warehouse.domain.exception.SkuNotFoundException;
import com.sotatek.warehouse.domain.model.Inventory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryService {

    private final InventoryRepositoryPort inventories;

    public InventoryService(InventoryRepositoryPort inventories) {
        this.inventories = inventories;
    }

    @Transactional(readOnly = true)
    public Inventory get(String sku) {
        return inventories.findBySku(sku)
            .orElseThrow(() -> new SkuNotFoundException(sku));
    }
}
