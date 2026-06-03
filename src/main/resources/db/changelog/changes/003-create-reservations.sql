--liquibase formatted sql

--changeset warehouse:003-create-reservations
CREATE TABLE reservations (
    id          UUID         PRIMARY KEY,
    order_id    VARCHAR(64)  NOT NULL,
    status      VARCHAR(16)  NOT NULL CHECK (status IN ('PENDING','CONFIRMED','CANCELLED')),
    created_at  TIMESTAMPTZ  NOT NULL
);

CREATE INDEX idx_reservations_order_id ON reservations(order_id);
CREATE INDEX idx_reservations_status   ON reservations(status);
--rollback DROP TABLE reservations;
