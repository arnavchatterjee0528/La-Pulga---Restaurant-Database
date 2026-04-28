-- Restaurant Management System - MySQL (normalized)
-- Run once: mysql -u root -p < sql/schema.sql

CREATE DATABASE IF NOT EXISTS restaurant_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE restaurant_db;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS bill;
DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS menu;
DROP TABLE IF EXISTS customer;
SET FOREIGN_KEY_CHECKS = 1;

-- Customer 1 ---* Order
CREATE TABLE customer (
  customer_id INT AUTO_INCREMENT PRIMARY KEY,
  name        VARCHAR(100) NOT NULL,
  phone       VARCHAR(20)  NOT NULL
);

-- Menu items
CREATE TABLE menu (
  item_id   INT AUTO_INCREMENT PRIMARY KEY,
  item_name VARCHAR(120) NOT NULL,
  price     DECIMAL(10,2) NOT NULL,
  stock_qty INT NOT NULL DEFAULT 50,
  CONSTRAINT chk_menu_price CHECK (price >= 0),
  CONSTRAINT chk_menu_stock CHECK (stock_qty >= 0)
);

CREATE TABLE orders (
  order_id    INT AUTO_INCREMENT PRIMARY KEY,
  customer_id INT NOT NULL,
  order_date  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_orders_customer
    FOREIGN KEY (customer_id) REFERENCES customer(customer_id)
    ON DELETE RESTRICT ON UPDATE CASCADE
);

-- Order * --- * Menu (resolved by line items)
CREATE TABLE order_items (
  order_id INT NOT NULL,
  item_id  INT NOT NULL,
  quantity INT NOT NULL,
  PRIMARY KEY (order_id, item_id),
  CONSTRAINT fk_oi_order
    FOREIGN KEY (order_id) REFERENCES orders(order_id)
    ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_oi_item
    FOREIGN KEY (item_id) REFERENCES menu(item_id)
    ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT chk_oi_qty CHECK (quantity > 0)
);

-- One bill row per order (total computed from line items)
CREATE TABLE bill (
  bill_id      INT AUTO_INCREMENT PRIMARY KEY,
  order_id     INT NOT NULL,
  total_amount DECIMAL(12,2) NOT NULL,
  UNIQUE KEY uq_bill_order (order_id),
  CONSTRAINT fk_bill_order
    FOREIGN KEY (order_id) REFERENCES orders(order_id)
    ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT chk_bill_total CHECK (total_amount >= 0)
);

-- CHECK requires MySQL 8.0.16+. On older MySQL, remove the CONSTRAINT ... CHECK lines.

INSERT INTO customer (name, phone) VALUES
  ('Demo Customer', '555-0100'),
  ('Jane Doe', '555-0199');

-- Menu prices are stored in Indian Rupees (INR)
INSERT INTO menu (item_name, price, stock_qty) VALUES
  ('Margherita Pizza', 829.17, 50),
  ('Garlic Bread', 373.50, 50),
  ('Cola', 165.17, 50),
  ('House Salad', 518.75, 50);
