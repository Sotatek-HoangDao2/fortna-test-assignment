package com.sotatek.warehouse.domain.exception;

public class InsufficientStockException extends DomainException {
    public InsufficientStockException(String sku, long available, long requested) {
        super("INSUFFICIENT_STOCK",
            "SKU " + sku + " has only " + available + " units available, " + requested + " were requested");
    }
}
