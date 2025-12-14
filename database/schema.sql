-- =====================================================
-- SWEET SHOP DATABASE SCHEMA
-- PostgreSQL Database Schema Definition
-- =====================================================

-- Create database (run as superuser if needed)
-- CREATE DATABASE sweetshop_db;

-- Connect to the database
-- \c sweetshop_db

-- =====================================================
-- USERS TABLE
-- =====================================================
CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'USER',
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    
    CONSTRAINT chk_role CHECK (role IN ('USER', 'ADMIN'))
);

-- Index for faster lookups
CREATE INDEX IF NOT EXISTS idx_users_username ON users(username);
CREATE INDEX IF NOT EXISTS idx_users_email ON users(email);

-- =====================================================
-- SWEETS TABLE
-- =====================================================
CREATE TABLE IF NOT EXISTS sweets (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    price DECIMAL(12, 2) NOT NULL,
    quantity INTEGER NOT NULL DEFAULT 0,
    description VARCHAR(500),
    image_url VARCHAR(500),
    is_available BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,
    
    CONSTRAINT chk_price_positive CHECK (price > 0),
    CONSTRAINT chk_quantity_non_negative CHECK (quantity >= 0)
);

-- Indexes for search optimization
CREATE INDEX IF NOT EXISTS idx_sweets_name ON sweets(LOWER(name));
CREATE INDEX IF NOT EXISTS idx_sweets_category ON sweets(LOWER(category));
CREATE INDEX IF NOT EXISTS idx_sweets_price ON sweets(price);
CREATE INDEX IF NOT EXISTS idx_sweets_available ON sweets(is_available) WHERE is_available = TRUE;

-- =====================================================
-- PURCHASES TABLE
-- =====================================================
CREATE TABLE IF NOT EXISTS purchases (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    sweet_id BIGINT NOT NULL,
    quantity INTEGER NOT NULL,
    unit_price DECIMAL(12, 2) NOT NULL,
    total_price DECIMAL(12, 2) NOT NULL,
    purchased_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_purchases_user 
        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_purchases_sweet 
        FOREIGN KEY (sweet_id) REFERENCES sweets(id) ON DELETE CASCADE,
    CONSTRAINT chk_purchase_quantity_positive CHECK (quantity > 0),
    CONSTRAINT chk_purchase_prices_positive CHECK (unit_price > 0 AND total_price > 0)
);

-- Indexes for query optimization
CREATE INDEX IF NOT EXISTS idx_purchases_user ON purchases(user_id);
CREATE INDEX IF NOT EXISTS idx_purchases_sweet ON purchases(sweet_id);
CREATE INDEX IF NOT EXISTS idx_purchases_date ON purchases(purchased_at DESC);

-- =====================================================
-- COMMENTS
-- =====================================================
COMMENT ON TABLE users IS 'Stores user account information including authentication and role data';
COMMENT ON TABLE sweets IS 'Stores sweet/candy product information for the shop inventory';
COMMENT ON TABLE purchases IS 'Stores purchase transaction records';

COMMENT ON COLUMN users.role IS 'User role: USER (customer) or ADMIN (administrator)';
COMMENT ON COLUMN sweets.is_available IS 'Whether the sweet is available for purchase (can be disabled by admin)';
COMMENT ON COLUMN purchases.total_price IS 'Calculated as unit_price * quantity';
