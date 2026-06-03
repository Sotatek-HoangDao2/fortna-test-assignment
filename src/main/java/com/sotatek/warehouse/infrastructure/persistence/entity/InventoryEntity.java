package com.sotatek.warehouse.infrastructure.persistence.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "inventory")
public class InventoryEntity {

    @Id
    @Column(name = "sku", nullable = false, length = 64)
    private String sku;

    @Column(name = "total_stock", nullable = false)
    private long totalStock;

    @Column(name = "available_stock", nullable = false)
    private long availableStock;

    @Column(name = "reserved_stock", nullable = false)
    private long reservedStock;

    @Version
    @Column(name = "version", nullable = false)
    private long version;

    protected InventoryEntity() {}

    public InventoryEntity(String sku, long totalStock, long availableStock, long reservedStock) {
        this.sku = sku;
        this.totalStock = totalStock;
        this.availableStock = availableStock;
        this.reservedStock = reservedStock;
    }

    public String getSku() { return sku; }
    public long getTotalStock() { return totalStock; }
    public long getAvailableStock() { return availableStock; }
    public long getReservedStock() { return reservedStock; }
    public long getVersion() { return version; }

    public void setTotalStock(long totalStock) { this.totalStock = totalStock; }
    public void setAvailableStock(long availableStock) { this.availableStock = availableStock; }
    public void setReservedStock(long reservedStock) { this.reservedStock = reservedStock; }
}
