package com.sotatek.warehouse.application.port.out;

import com.sotatek.warehouse.domain.model.Inventory;

import java.util.List;
import java.util.Optional;

public interface InventoryRepositoryPort {

    Optional<Inventory> findBySku(String sku);

    /**
     * Returns inventory rows for the given SKUs with a pessimistic write lock
     * (SELECT ... FOR UPDATE). Rows MUST be loaded in a deterministic order
     * (e.g. ORDER BY sku) to avoid deadlocks between concurrent reservations.
     */
    List<Inventory> lockBySkus(List<String> skusSortedAscending);

    void save(Inventory inventory);
}
