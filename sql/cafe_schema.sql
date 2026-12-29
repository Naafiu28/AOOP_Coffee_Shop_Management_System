-- ============================================================
-- Coffee Shop Management System — MySQL 8.0 Schema & Seed Data
-- Course: Advanced Object-Oriented Programming (AOOP)
-- ============================================================

CREATE DATABASE IF NOT EXISTS cafe_shop
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE cafe_shop;

CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(60) NOT NULL UNIQUE,
    full_name VARCHAR(120) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('ADMIN', 'BARISTA', 'MANAGER') NOT NULL DEFAULT 'BARISTA',
    security_question VARCHAR(255) NOT NULL,
    security_answer_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS menu_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    prod_id VARCHAR(24) NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    category ENUM('HOT_COFFEE', 'COLD_DRINK', 'BAKERY') NOT NULL,
    price DECIMAL(10, 2) NOT NULL CHECK (price >= 0),
    stock INT NOT NULL DEFAULT 0 CHECK (stock >= 0),
    status ENUM('AVAILABLE', 'UNAVAILABLE') NOT NULL DEFAULT 'AVAILABLE',
    attribute_note VARCHAR(120) NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS orders (
    id INT AUTO_INCREMENT PRIMARY KEY,
    order_code VARCHAR(32) NOT NULL UNIQUE,
    customer_name VARCHAR(120) NOT NULL,
    discount_type VARCHAR(40) NOT NULL DEFAULT 'Standard',
    subtotal DECIMAL(10, 2) NOT NULL,
    discount_amount DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    tax_amount DECIMAL(10, 2) NOT NULL,
    total_amount DECIMAL(10, 2) NOT NULL,
    amount_paid DECIMAL(10, 2) NOT NULL,
    change_due DECIMAL(10, 2) NOT NULL,
    served_by VARCHAR(60) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS order_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    prod_id VARCHAR(24) NOT NULL,
    item_name VARCHAR(120) NOT NULL,
    unit_price DECIMAL(10, 2) NOT NULL,
    quantity INT NOT NULL CHECK (quantity > 0),
    line_total DECIMAL(10, 2) NOT NULL,
    CONSTRAINT fk_order_items_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    CONSTRAINT fk_order_items_product FOREIGN KEY (prod_id) REFERENCES menu_items(prod_id) ON DELETE RESTRICT
);

-- Sample menu seed data
INSERT INTO menu_items (prod_id, name, category, price, stock, status, attribute_note) VALUES
    ('CF-101', 'Classic Espresso',     'HOT_COFFEE', 3.00, 50, 'AVAILABLE', 'Double Shot'),
    ('CF-102', 'Caffe Latte',          'HOT_COFFEE', 4.50, 45, 'AVAILABLE', 'Steamed Milk'),
    ('CF-103', 'Cappuccino',           'HOT_COFFEE', 4.25, 40, 'AVAILABLE', 'Foamed Milk'),
    ('CF-104', 'Caramel Macchiato',    'HOT_COFFEE', 5.00, 35, 'AVAILABLE', 'Vanilla & Caramel'),
    ('CD-201', 'Iced Americano',       'COLD_DRINK', 3.75, 40, 'AVAILABLE', 'Chilled 16oz'),
    ('CD-202', 'Matcha Iced Latte',    'COLD_DRINK', 5.25, 30, 'AVAILABLE', 'Ceremonial Matcha'),
    ('CD-203', 'Cold Brew Tonic',      'COLD_DRINK', 4.75, 25, 'AVAILABLE', 'Citrus Peel'),
    ('BK-301', 'Butter Croissant',     'BAKERY',     3.50, 28, 'AVAILABLE', 'Baked Fresh'),
    ('BK-302', 'Chocolate Muffin',     'BAKERY',     3.25, 32, 'AVAILABLE', 'Dark Chocolate'),
    ('BK-303', 'Blueberry Cheesecake', 'BAKERY',     5.50, 18, 'AVAILABLE', 'Chilled Slice')
ON DUPLICATE KEY UPDATE name = VALUES(name);

-- Useful summary views for dashboard KPIs
CREATE OR REPLACE VIEW v_daily_sales AS
SELECT
    DATE(created_at) AS sale_date,
    COUNT(*) AS total_orders,
    SUM(total_amount) AS daily_revenue
FROM orders
GROUP BY DATE(created_at);

CREATE OR REPLACE VIEW v_top_products AS
SELECT
    prod_id,
    item_name,
    SUM(quantity) AS total_units_sold,
    SUM(line_total) AS total_sales
FROM order_items
GROUP BY prod_id, item_name
ORDER BY total_units_sold DESC;
