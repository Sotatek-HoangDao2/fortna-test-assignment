--liquibase formatted sql

--changeset warehouse:004-create-reservation-items
CREATE TABLE reservation_items (
    id              BIGSERIAL    PRIMARY KEY,
    reservation_id  UUID         NOT NULL REFERENCES reservations(id) ON DELETE CASCADE,
    sku             VARCHAR(64)  NOT NULL REFERENCES products(sku),
    quantity        INTEGER      NOT NULL CHECK (quantity > 0),
    CONSTRAINT uq_reservation_item UNIQUE (reservation_id, sku)
);

CREATE INDEX idx_reservation_items_sku ON reservation_items(sku);
--rollback DROP TABLE reservation_items;
