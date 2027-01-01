-- Brew & Bean, MySQL 8.0
-- Load it once:  mysql -u root -p < sql/cafe_schema.sql
-- The app adds the menu and the two demo accounts the first time it connects.

CREATE DATABASE IF NOT EXISTS cafe_shop CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE cafe_shop;

CREATE TABLE IF NOT EXISTS users (
    id                   INT AUTO_INCREMENT PRIMARY KEY,
    username             VARCHAR(40)  NOT NULL UNIQUE,
    full_name            VARCHAR(120) NOT NULL,
    password_hash        VARCHAR(255) NOT NULL,
    role                 ENUM ('ADMIN', 'MANAGER', 'BARISTA') NOT NULL DEFAULT 'BARISTA',
    security_question    VARCHAR(255) NOT NULL,
    security_answer_hash VARCHAR(255) NOT NULL,
    created_at           TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS menu_items (
    prod_id    VARCHAR(24)   NOT NULL PRIMARY KEY,
    name       VARCHAR(120)  NOT NULL,
    category   ENUM ('HOT_COFFEE', 'COLD_DRINK', 'BAKERY') NOT NULL,
    price      DECIMAL(10, 2) NOT NULL CHECK (price >= 0),
    stock      INT           NOT NULL DEFAULT 0 CHECK (stock >= 0),
    on_sale    BOOLEAN       NOT NULL DEFAULT TRUE,
    note       VARCHAR(120)  NOT NULL DEFAULT '',
    recipe     VARCHAR(255)  NOT NULL DEFAULT '' COMMENT 'from the bottom of the cup up, e.g. espresso 2|milk 6|foam 1',
    deleted_at TIMESTAMP     NULL COMMENT 'set instead of deleting the row, because old receipts refer to it',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS orders (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    order_code      VARCHAR(12)    NOT NULL UNIQUE,
    customer_name   VARCHAR(120)   NOT NULL,
    discount_type   VARCHAR(40)    NOT NULL,
    subtotal        DECIMAL(10, 2) NOT NULL,
    discount_amount DECIMAL(10, 2) NOT NULL,
    tax_amount      DECIMAL(10, 2) NOT NULL,
    total_amount    DECIMAL(10, 2) NOT NULL,
    amount_paid     DECIMAL(10, 2) NOT NULL,
    change_due      DECIMAL(10, 2) NOT NULL CHECK (change_due >= 0),
    served_by       VARCHAR(120)   NOT NULL,
    created_at      DATETIME       NOT NULL,
    INDEX idx_orders_created (created_at),
    CHECK (total_amount = subtotal - discount_amount + tax_amount),
    CHECK (change_due = amount_paid - total_amount)
);

-- item_name and unit_price are copies on purpose: a receipt must not change when the menu does.
CREATE TABLE IF NOT EXISTS order_items (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    order_id   INT            NOT NULL,
    prod_id    VARCHAR(24)    NOT NULL,
    item_name  VARCHAR(120)   NOT NULL,
    unit_price DECIMAL(10, 2) NOT NULL,
    quantity   INT            NOT NULL CHECK (quantity > 0),
    line_total DECIMAL(10, 2) NOT NULL,
    CHECK (line_total = unit_price * quantity),
    FOREIGN KEY (order_id) REFERENCES orders (id) ON DELETE CASCADE,
    FOREIGN KEY (prod_id) REFERENCES menu_items (prod_id)
);

CREATE OR REPLACE VIEW v_daily_sales AS
SELECT DATE(o.created_at) AS sale_date, COUNT(*) AS total_orders, SUM(o.total_amount) AS takings, SUM(i.units) AS units_sold
FROM orders o
         JOIN (SELECT order_id, SUM(quantity) AS units FROM order_items GROUP BY order_id) i ON i.order_id = o.id
GROUP BY DATE(o.created_at);

CREATE OR REPLACE VIEW v_top_products AS
SELECT i.prod_id, MAX(m.name) AS name, MAX(m.category) AS category, SUM(i.quantity) AS units_sold, SUM(i.line_total) AS sales_before_discount
FROM order_items i
         JOIN menu_items m ON m.prod_id = i.prod_id
GROUP BY i.prod_id
ORDER BY units_sold DESC;
