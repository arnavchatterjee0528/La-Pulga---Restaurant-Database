-- Add stock tracking to existing menu table without dropping data.
-- Run once: mysql -u root -p restaurant_db < sql/add_menu_stock.sql

USE restaurant_db;

SET @has_stock_col := (
  SELECT COUNT(*)
  FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'menu'
    AND COLUMN_NAME = 'stock_qty'
);

SET @sql_add_stock_col := IF(
  @has_stock_col = 0,
  'ALTER TABLE menu ADD COLUMN stock_qty INT NOT NULL DEFAULT 50',
  'SELECT 1'
);
PREPARE stmt_add_stock_col FROM @sql_add_stock_col;
EXECUTE stmt_add_stock_col;
DEALLOCATE PREPARE stmt_add_stock_col;

UPDATE menu
SET stock_qty = 50
WHERE stock_qty IS NULL;

-- Keep stock non-negative (when CHECK constraints are supported and not already present).
SET @has_stock_chk := (
  SELECT COUNT(*)
  FROM information_schema.TABLE_CONSTRAINTS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'menu'
    AND CONSTRAINT_NAME = 'chk_menu_stock'
    AND CONSTRAINT_TYPE = 'CHECK'
);

SET @sql_add_stock_chk := IF(
  @has_stock_chk = 0,
  'ALTER TABLE menu ADD CONSTRAINT chk_menu_stock CHECK (stock_qty >= 0)',
  'SELECT 1'
);
PREPARE stmt_add_stock_chk FROM @sql_add_stock_chk;
EXECUTE stmt_add_stock_chk;
DEALLOCATE PREPARE stmt_add_stock_chk;
