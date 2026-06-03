--liquibase formatted sql

--changeset warehouse:002-create-inventory
CREATE TABLE inventory (
    sku             VARCHAR(64) PRIMARY KEY REFERENCES products(sku),
    total_stock     BIGINT      NOT NULL CHECK (total_stock     >= 0),
    available_stock BIGINT      NOT NULL CHECK (available_stock >= 0),
    reserved_stock  BIGINT      NOT NULL CHECK (reserved_stock  >= 0),
    version         BIGINT      NOT NULL DEFAULT 0,
    CONSTRAINT inventory_balance CHECK (total_stock = available_stock + reserved_stock)
);
--rollback DROP TABLE inventory;
