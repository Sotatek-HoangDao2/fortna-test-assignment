--liquibase formatted sql

--changeset warehouse:001-create-products
CREATE TABLE products (
    sku         VARCHAR(64)  PRIMARY KEY,
    name        VARCHAR(255) NOT NULL,
    description TEXT
);
--rollback DROP TABLE products;
