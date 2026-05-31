--liquibase formatted sql

--changeset KRONIX:001-create-customers
CREATE TABLE customers (
    id BIGSERIAL PRIMARY KEY,
    age INTEGER NOT NULL,
    gender VARCHAR(16) NOT NULL,
    region VARCHAR(160) NOT NULL,
    registration_date DATE NOT NULL,
    orders_count INTEGER NOT NULL,
    average_check NUMERIC(14, 2) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_customers_age CHECK (age BETWEEN 0 AND 120),
    CONSTRAINT chk_customers_gender CHECK (gender IN ('MALE', 'FEMALE', 'OTHER')),
    CONSTRAINT chk_customers_orders_count CHECK (orders_count >= 0),
    CONSTRAINT chk_customers_average_check CHECK (average_check >= 0)
);

CREATE INDEX idx_customers_gender ON customers (gender);
CREATE INDEX idx_customers_region ON customers (region);
CREATE INDEX idx_customers_registration_date ON customers (registration_date);
CREATE INDEX idx_customers_orders_count ON customers (orders_count);
CREATE INDEX idx_customers_average_check ON customers (average_check);

--rollback DROP TABLE customers;
