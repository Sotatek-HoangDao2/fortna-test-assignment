package com.sotatek.warehouse.domain.model;

/**
 * Inventory aggregate — one row per SKU.
 *
 * Invariants enforced in-memory:
 *   total = available + reserved
 *   available >= 0
 *   reserved >= 0
 */
public class Inventory {

    private final String sku;
    private long totalStock;
    private long availableStock;
    private long reservedStock;
    private long version;

    public Inventory(String sku, long totalStock, long availableStock,
                     long reservedStock, long version) {
        this.sku = sku;
        this.totalStock = totalStock;
        this.availableStock = availableStock;
        this.reservedStock = reservedStock;
        this.version = version;
    }

    /** Decrement available, increment reserved. Caller must ensure row lock. */
    public void reserve(long qty) {
        if (qty <= 0) throw new IllegalArgumentException("qty must be > 0");
        if (availableStock < qty) {
            throw new IllegalStateException(
                "Insufficient stock for SKU " + sku +
                ": available=" + availableStock + ", requested=" + qty);
        }
        availableStock -= qty;
        reservedStock += qty;
    }

    /** Release a previously reserved quantity back to available. */
    public void release(long qty) {
        if (qty <= 0) throw new IllegalArgumentException("qty must be > 0");
        if (reservedStock < qty) {
            throw new IllegalStateException(
                "Cannot release " + qty + " from reserved=" + reservedStock + " for SKU " + sku);
        }
        reservedStock -= qty;
        availableStock += qty;
    }

    /** Confirm reservation — reserved stock leaves the warehouse permanently. */
    public void confirm(long qty) {
        if (qty <= 0) throw new IllegalArgumentException("qty must be > 0");
        if (reservedStock < qty) {
            throw new IllegalStateException(
                "Cannot confirm " + qty + " from reserved=" + reservedStock + " for SKU " + sku);
        }
        reservedStock -= qty;
        totalStock -= qty;
    }

    public String getSku() { return sku; }
    public long getTotalStock() { return totalStock; }
    public long getAvailableStock() { return availableStock; }
    public long getReservedStock() { return reservedStock; }
    public long getVersion() { return version; }
}
