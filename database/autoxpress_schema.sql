-- =============================================================================
-- AutoXpress Uganda Limited (Kisenyi, Kampala)
-- Minimalist 3-Table Relational Schema for XAMPP MySQL
-- Short, easy-to-type table names: stock, sales, clinic
-- =============================================================================

DROP DATABASE IF EXISTS autoxpress_db;
CREATE DATABASE autoxpress_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE autoxpress_db;

-- 1. STOCK TABLE ("Acquire" Book: New/Used Tires & Imported Spare Parts)
CREATE TABLE stock (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    item_name      VARCHAR(150)  NOT NULL,
    category       VARCHAR(30)   NOT NULL, -- NEW_TIRE, USED_TIRE, SPARE_PART
    vehicle_size   VARCHAR(120)  NOT NULL,
    origin_country VARCHAR(30)   NOT NULL, -- Italy, Germany, Japan, Kenya, China
    quantity       INT           NOT NULL,
    unit_cost      DECIMAL(12,2) NOT NULL,
    resale_price   DECIMAL(12,2) NOT NULL,
    arrival_date   DATE          NOT NULL
) ENGINE=InnoDB;

-- 2. SALES TABLE ("Sales" Book: Cash & Deferred Credit Sales)
CREATE TABLE sales (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    stock_id       BIGINT        NOT NULL,
    customer_name  VARCHAR(150)  NOT NULL,
    customer_type  VARCHAR(30)   NOT NULL, -- INDIVIDUAL, ORGANIZATION
    quantity_sold  INT           NOT NULL,
    total_amount   DECIMAL(12,2) NOT NULL,
    profit         DECIMAL(12,2) NOT NULL,
    payment_type   VARCHAR(20)   NOT NULL, -- CASH, DEFERRED
    amount_paid    DECIMAL(12,2) NOT NULL,
    balance_due    DECIMAL(12,2) NOT NULL,
    due_date       DATE          NULL,
    payment_status VARCHAR(20)   NOT NULL, -- PAID, PARTIAL, PENDING
    sale_date      DATE          NOT NULL,
    CONSTRAINT fk_sales_stock FOREIGN KEY (stock_id) REFERENCES stock(id)
) ENGINE=InnoDB;

-- 3. CLINIC TABLE ("Tire Clinic" Book: Motorist Tire Repair Logs)
CREATE TABLE clinic (
    id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
    motorist_name      VARCHAR(150)  NOT NULL,
    motorist_phone     VARCHAR(30)   NOT NULL,
    vehicle_reg        VARCHAR(30)   NOT NULL,
    damage_description VARCHAR(300)  NOT NULL,
    service_done       VARCHAR(300)  NOT NULL,
    service_fee        DECIMAL(12,2) NOT NULL,
    payment_status     VARCHAR(20)   NOT NULL, -- PAID, DEFERRED
    service_date       DATE          NOT NULL
) ENGINE=InnoDB;

-- 4. LOGIN TABLE (Database-Backed Authentication & Password Updates)
CREATE TABLE login (
    id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50)  NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL
) ENGINE=InnoDB;

INSERT INTO login (username, password) VALUES ('root', 'root');
