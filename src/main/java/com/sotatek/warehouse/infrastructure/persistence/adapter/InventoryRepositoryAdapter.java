package com.sotatek.warehouse.infrastructure.persistence.adapter;

import com.sotatek.warehouse.application.port.out.InventoryRepositoryPort;
import com.sotatek.warehouse.domain.model.Inventory;
import com.sotatek.warehouse.infrastructure.persistence.entity.InventoryEntity;
import com.sotatek.warehouse.infrastructure.persistence.repository.JpaInventoryRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class InventoryRepositoryAdapter implements InventoryRepositoryPort {

    private final JpaInventoryRepository jpa;

    public InventoryRepositoryAdapter(JpaInventoryRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Optional<Inventory> findBySku(String sku) {
        return jpa.findById(sku).map(this::toDomain);
    }

    @Override
    public List<Inventory> lockBySkus(List<String> skus) {
        return jpa.lockBySkus(skus).stream().map(this::toDomain).toList();
    }

    @Override
    public void save(Inventory inventory) {
        InventoryEntity entity = jpa.findById(inventory.getSku())
            .orElseGet(() -> new InventoryEntity(inventory.getSku(), 0, 0, 0));
        entity.setTotalStock(inventory.getTotalStock());
        entity.setAvailableStock(inventory.getAvailableStock());
        entity.setReservedStock(inventory.getReservedStock());
        jpa.save(entity);
    }

    private Inventory toDomain(InventoryEntity e) {
        return new Inventory(e.getSku(), e.getTotalStock(),
            e.getAvailableStock(), e.getReservedStock(), e.getVersion());
    }
}
