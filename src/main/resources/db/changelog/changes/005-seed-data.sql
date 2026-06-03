--liquibase formatted sql

--changeset warehouse:005-seed-data
INSERT INTO products (sku, name, description) VALUES
    ('A100', 'Widget A', 'Sample widget A'),
    ('B200', 'Widget B', 'Sample widget B'),
    ('C300', 'Widget C', 'Sample widget C');

INSERT INTO inventory (sku, total_stock, available_stock, reserved_stock, version) VALUES
    ('A100', 100, 100, 0, 0),
    ('B200',  50,  50, 0, 0),
    ('C300',  10,  10, 0, 0);
