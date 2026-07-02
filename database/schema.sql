-- ============================================================
--  Vehicle Service Order Management System
--  Database Schema — PostgreSQL 16
--  PDP University | Samandar Orifjonov | 2026
-- ============================================================

-- 1. USERS
CREATE TABLE IF NOT EXISTS users (
    id         BIGSERIAL PRIMARY KEY,
    full_name  VARCHAR(255)        NOT NULL,
    email      VARCHAR(255) UNIQUE NOT NULL,
    password   VARCHAR(255)        NOT NULL,
    role       VARCHAR(20)         NOT NULL CHECK (role IN ('ADMIN', 'MECHANIC', 'CUSTOMER')),
    active     BOOLEAN             NOT NULL DEFAULT TRUE
);

-- 2. VEHICLES
CREATE TABLE IF NOT EXISTS vehicles (
    id            BIGSERIAL PRIMARY KEY,
    brand         VARCHAR(100) NOT NULL,
    model         VARCHAR(100) NOT NULL,
    year          INTEGER,
    license_plate VARCHAR(20)  UNIQUE NOT NULL,
    color         VARCHAR(50),
    customer_id   BIGINT REFERENCES users(id)
);

-- 3. SERVICE TYPES
CREATE TABLE IF NOT EXISTS service_types (
    id                   BIGSERIAL PRIMARY KEY,
    name                 VARCHAR(255) UNIQUE NOT NULL,
    description          TEXT,
    base_price           NUMERIC(15, 2) NOT NULL,
    default_mechanic_id  BIGINT REFERENCES users(id)
);

-- 4. SERVICE ORDERS
CREATE TABLE IF NOT EXISTS service_orders (
    id              BIGSERIAL PRIMARY KEY,
    customer_id     BIGINT REFERENCES users(id),
    vehicle_id      BIGINT REFERENCES vehicles(id),
    service_type_id BIGINT REFERENCES service_types(id),
    status          VARCHAR(20) NOT NULL CHECK (status IN ('PENDING','APPROVED','IN_PROGRESS','COMPLETED','CANCELLED')),
    description     TEXT,
    total_price     NUMERIC(15, 2),
    scheduled_date  DATE,
    created_at      TIMESTAMP,
    completed_at    TIMESTAMP
);

-- 5. SERVICE ORDER ASSIGNMENTS (mechanic assignment)
CREATE TABLE IF NOT EXISTS service_order_assignments (
    id               BIGSERIAL PRIMARY KEY,
    service_order_id BIGINT UNIQUE REFERENCES service_orders(id),
    mechanic_id      BIGINT REFERENCES users(id),
    assigned_at      TIMESTAMP
);

-- 6. USED PARTS
CREATE TABLE IF NOT EXISTS used_parts (
    id               BIGSERIAL PRIMARY KEY,
    service_order_id BIGINT REFERENCES service_orders(id),
    part_name        VARCHAR(255),
    quantity         INTEGER,
    unit_price       NUMERIC(15, 2)
);

-- 7. INVOICES
CREATE TABLE IF NOT EXISTS invoices (
    id               BIGSERIAL PRIMARY KEY,
    service_order_id BIGINT UNIQUE REFERENCES service_orders(id),
    invoice_number   VARCHAR(50),
    amount           NUMERIC(15, 2),
    created_at       TIMESTAMP,
    status           VARCHAR(10) NOT NULL CHECK (status IN ('UNPAID', 'PAID'))
);
