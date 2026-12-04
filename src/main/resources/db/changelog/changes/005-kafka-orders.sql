--liquibase formatted sql

--changeset cosmo:008-kafka-orders
CREATE TABLE kafka_orders (
    order_id UUID PRIMARY KEY,
    version BIGINT NOT NULL,
    total_amount_minor BIGINT NOT NULL CHECK (total_amount_minor > 0)
);
CREATE TABLE kafka_order_items (
    order_id UUID NOT NULL REFERENCES kafka_orders(order_id) ON DELETE CASCADE,
    position INTEGER NOT NULL,
    product_id UUID NOT NULL,
    quantity INTEGER NOT NULL CHECK (quantity > 0),
    PRIMARY KEY (order_id, position)
);
CREATE TABLE kafka_order_cat_names (
    order_id UUID NOT NULL REFERENCES kafka_orders(order_id) ON DELETE CASCADE,
    position INTEGER NOT NULL,
    cat_name VARCHAR(100) NOT NULL CHECK (btrim(cat_name) <> ''),
    PRIMARY KEY (order_id, position)
);
--rollback DROP TABLE kafka_order_cat_names;
--rollback DROP TABLE kafka_order_items;
--rollback DROP TABLE kafka_orders;
