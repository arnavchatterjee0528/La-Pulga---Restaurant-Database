-- Fill missing menu rows for item_id gaps 6, 8, 15 (28 rows → 31 rows when these ids were never inserted).
-- Run once against your database, e.g.: mysql -u root -p restaurant_db < sql/insert_menu_gaps_6_8_15.sql
--
-- If you already have rows with these ids, INSERT IGNORE skips them (no error).

USE restaurant_db;

INSERT IGNORE INTO menu (item_id, item_name, price) VALUES
  (6, 'Mozzarella Sticks', 159.00),
  (8, 'Caesar Salad', 179.00),
  (15, 'Latte', 119.00);
