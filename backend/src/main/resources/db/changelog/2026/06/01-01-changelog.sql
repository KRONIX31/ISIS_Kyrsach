-- liquibase formatted sql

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
    last_order_date DATE NOT NULL,
    monthly_orders_std_dev NUMERIC(10, 2) NOT NULL DEFAULT 0,
    CONSTRAINT chk_customers_age CHECK (age BETWEEN 0 AND 120),
    CONSTRAINT chk_customers_gender CHECK (gender IN ('MALE', 'FEMALE', 'OTHER')),
    CONSTRAINT chk_customers_orders_count CHECK (orders_count >= 0),
    CONSTRAINT chk_customers_average_check CHECK (average_check >= 0),
    CONSTRAINT chk_customers_monthly_orders_std_dev CHECK (monthly_orders_std_dev >= 0)
);