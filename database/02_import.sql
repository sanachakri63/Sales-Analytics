-- =====================================================================
-- 02_import.sql
-- Loads the Kaggle "Sample - Superstore.csv" into MySQL.
--
-- BEFORE RUNNING:
--   1. Run 01_schema.sql.
--   2. Find the folder MySQL is allowed to read files from:
--          SHOW VARIABLES LIKE 'secure_file_priv';
--      On Windows this is usually:
--          C:\ProgramData\MySQL\MySQL Server 8.0\Uploads\
--      (ProgramData is a hidden folder: type the path in File Explorer.)
--   3. Copy the CSV into that folder and rename it to:  superstore.csv
--   4. Run this whole script as root in MySQL Workbench.
-- =====================================================================

USE superstore_db;

-- Workbench blocks UPDATE/DELETE without a key column in WHERE.
-- We need that here, so switch "safe updates" off for this session only.
SET SQL_SAFE_UPDATES = 0;

-- ---------------------------------------------------------------------
-- STEP 1: copy the raw CSV into the staging table (everything as text)
-- ---------------------------------------------------------------------
TRUNCATE TABLE staging_superstore;

LOAD DATA INFILE 'C:/ProgramData/MySQL/MySQL Server 8.0/Uploads/superstore.csv'
INTO TABLE staging_superstore
CHARACTER SET latin1                 -- the Kaggle file is Windows-1252 encoded
FIELDS TERMINATED BY ','
OPTIONALLY ENCLOSED BY '"'           -- product names like "Chair, Black" are quoted
LINES TERMINATED BY '\n'
IGNORE 1 LINES                       -- skip the header row
(row_id, order_id, order_date, ship_date, ship_mode, customer_id, customer_name,
 segment, country, city, state, postal_code, region, product_id, category,
 sub_category, product_name, sales, quantity, discount, @profit)
SET profit = TRIM(TRAILING '\r' FROM @profit);   -- remove Windows line ending

-- Expected: 9994
SELECT COUNT(*) AS staged_rows FROM staging_superstore;

-- ---------------------------------------------------------------------
-- STEP 2: clean the text values
-- ---------------------------------------------------------------------
UPDATE staging_superstore
SET order_id      = TRIM(order_id),
    customer_id   = TRIM(customer_id),
    customer_name = TRIM(customer_name),
    product_id    = TRIM(product_id),
    product_name  = TRIM(product_name),
    region        = TRIM(region),
    category      = TRIM(category),
    sub_category  = TRIM(sub_category),
    postal_code   = NULLIF(TRIM(postal_code), '');

-- Dates arrive as text. Convert every known format to ISO 'YYYY-MM-DD'.
--   11/8/2016  (month/day/year)  <- the usual Kaggle format
--   08-11-2016 (day-month-year)  <- if the file was re-saved by Excel in some locales
UPDATE staging_superstore
SET order_date = DATE_FORMAT(STR_TO_DATE(order_date, '%m/%d/%Y'), '%Y-%m-%d'),
    ship_date  = DATE_FORMAT(STR_TO_DATE(ship_date,  '%m/%d/%Y'), '%Y-%m-%d')
WHERE order_date LIKE '%/%';

UPDATE staging_superstore
SET order_date = DATE_FORMAT(STR_TO_DATE(order_date, '%d-%m-%Y'), '%Y-%m-%d'),
    ship_date  = DATE_FORMAT(STR_TO_DATE(ship_date,  '%d-%m-%Y'), '%Y-%m-%d')
WHERE order_date REGEXP '^[0-9]{1,2}-[0-9]{1,2}-[0-9]{4}$';

-- Expected: 0 (every date was understood)
SELECT COUNT(*) AS bad_dates
FROM staging_superstore
WHERE order_date IS NULL OR ship_date IS NULL
   OR order_date NOT REGEXP '^[0-9]{4}-[0-9]{2}-[0-9]{2}$';

-- ---------------------------------------------------------------------
-- STEP 3: fill the lookup tables (parents first, because of foreign keys)
-- ---------------------------------------------------------------------
DELETE FROM order_items;
DELETE FROM orders;
DELETE FROM products;
DELETE FROM customers;
DELETE FROM categories;
DELETE FROM regions;

INSERT INTO regions (region_name)
SELECT DISTINCT region
FROM staging_superstore
ORDER BY region;

INSERT INTO categories (category_name, sub_category)
SELECT DISTINCT category, sub_category
FROM staging_superstore
ORDER BY category, sub_category;

-- One row per customer ID. MIN() just picks the value (they are all the same).
INSERT INTO customers (customer_id, customer_name, segment)
SELECT customer_id, MIN(customer_name), MIN(segment)
FROM staging_superstore
GROUP BY customer_id;

-- One row per (Product ID, Product Name) pair: keeps the original data intact.
INSERT INTO products (product_id, product_name, category_id)
SELECT s.product_id, s.product_name, MIN(c.category_id)
FROM staging_superstore s
JOIN categories c
  ON c.category_name = s.category
 AND c.sub_category  = s.sub_category
GROUP BY s.product_id, s.product_name;

-- ---------------------------------------------------------------------
-- STEP 4: orders (one row per Order ID)
-- ---------------------------------------------------------------------
INSERT INTO orders (order_id, order_date, ship_date, ship_mode, customer_id,
                    country, city, state, postal_code, region_id)
SELECT s.order_id,
       MIN(CAST(s.order_date AS DATE)),
       MIN(CAST(s.ship_date  AS DATE)),
       MIN(s.ship_mode),
       MIN(s.customer_id),
       MIN(s.country),
       MIN(s.city),
       MIN(s.state),
       MIN(s.postal_code),
       MIN(r.region_id)
FROM staging_superstore s
JOIN regions r ON r.region_name = s.region
GROUP BY s.order_id;

-- ---------------------------------------------------------------------
-- STEP 5: order items (one row per CSV line, keeping the original Row ID)
-- ---------------------------------------------------------------------
INSERT INTO order_items (row_id, order_id, product_key, sales, quantity, discount, profit)
SELECT CAST(s.row_id AS UNSIGNED),
       s.order_id,
       p.product_key,
       CAST(s.sales    AS DECIMAL(12,4)),
       CAST(s.quantity AS UNSIGNED),
       CAST(s.discount AS DECIMAL(5,2)),
       CAST(s.profit   AS DECIMAL(12,4))
FROM staging_superstore s
JOIN products p
  ON p.product_id   = s.product_id
 AND p.product_name = s.product_name;

SET SQL_SAFE_UPDATES = 1;

-- ---------------------------------------------------------------------
-- STEP 6: check the result
-- Expected (approximately):
--   regions 4 | categories 17 | customers 793 | orders 5009 | order_items 9994
--   products ~1,890 (1,862 unique Product IDs; a few IDs have 2 names)
--   total_sales ~2,297,200.86 | total_profit ~286,397.02 | quantity 37,873
-- ---------------------------------------------------------------------
SELECT 'regions'     AS table_name, COUNT(*) AS row_count FROM regions
UNION ALL SELECT 'categories',  COUNT(*) FROM categories
UNION ALL SELECT 'customers',   COUNT(*) FROM customers
UNION ALL SELECT 'products',    COUNT(*) FROM products
UNION ALL SELECT 'orders',      COUNT(*) FROM orders
UNION ALL SELECT 'order_items', COUNT(*) FROM order_items;

SELECT ROUND(SUM(sales), 2)  AS total_sales,
       ROUND(SUM(profit), 2) AS total_profit,
       SUM(quantity)         AS total_quantity
FROM order_items;

-- Sanity check: staging totals must equal the final totals.
SELECT ROUND(SUM(CAST(sales AS DECIMAL(12,4))), 2) AS staging_sales FROM staging_superstore;
