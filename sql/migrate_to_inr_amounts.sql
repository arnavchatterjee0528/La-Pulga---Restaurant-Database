-- One-time migration: convert amounts that were stored in the old "dollar book" scale
-- into Indian Rupees using the same 83.00 factor the app used before going INR-only.
-- Run ONLY ONCE after backing up your database:
--   mysql -u root -p restaurant_db < sql/migrate_to_inr_amounts.sql
--
-- If your data was already true rupees, do NOT run this file (it would multiply again).

USE restaurant_db;

UPDATE menu
SET price = ROUND(price * 83.00, 2)
WHERE 1 = 1;

UPDATE bill
SET total_amount = ROUND(total_amount * 83.00, 2)
WHERE 1 = 1;
