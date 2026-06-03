package com.sotatek.warehouse.domain.exception;

public class SkuNotFoundException extends DomainException {
    public SkuNotFoundException(String sku) {
        super("SKU_NOT_FOUND", "SKU " + sku + " not found");
    }
}
