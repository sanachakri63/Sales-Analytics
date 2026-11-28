-- =====================================================================
-- 01_schema.sql
-- Creates the superstore_db database and its 6 normalized tables.
-- Run this FIRST in MySQL Workbench (File > Open SQL Script > Execute ⚡).
-- Safe to re-run: it drops and recreates everything.
-- =====================================================================

DROP DATABASE IF EXISTS superstore_db;
CREATE DATABASE superstore_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_0900_ai_ci;

USE superstore_db;

-- ---------------------------------------------------------------------
-- 1. regions : the 4 US sales regions (Central, East, South, West)
-- ---------------------------------------------------------------------
CREATE TABLE regions (
  region_id    INT          NOT NULL AUTO_INCREMENT,
  region_name  VARCHAR(50)  NOT NULL,
  PRIMARY KEY (region_id),
  UNIQUE KEY uq_regions_name (region_name)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- 2. categories : one row per Category + Sub-Category pair
--    e.g. (Furniture, Chairs), (Technology, Phones) -> 17 rows
-- ---------------------------------------------------------------------
CREATE TABLE categories (
  category_id    INT          NOT NULL AUTO_INCREMENT,
  category_name  VARCHAR(50)  NOT NULL,
  sub_category   VARCHAR(50)  NOT NULL,
  PRIMARY KEY (category_id),
  UNIQUE KEY uq_categories_pair (category_name, sub_category)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- 3. customers : one row per Customer ID (e.g. CG-12520)
-- ---------------------------------------------------------------------
CREATE TABLE customers (
  customer_id    VARCHAR(20)  NOT NULL,
  customer_name  VARCHAR(100) NOT NULL,
  segment        VARCHAR(30)  NOT NULL,          -- Consumer / Corporate / Home Office
  PRIMARY KEY (customer_id),
  KEY idx_customers_name (customer_name),        -- speeds up "search by customer name"
  KEY idx_customers_segment (segment)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- 4. products
--    NOTE: in the Superstore file a few Product IDs are reused for two
--    different product names. To PRESERVE the original information we use
--    a surrogate key (product_key) and keep the original product_id as data.
-- ---------------------------------------------------------------------
CREATE TABLE products (
  product_key    INT           NOT NULL AUTO_INCREMENT,
  product_id     VARCHAR(30)   NOT NULL,          -- original ID, e.g. FUR-BO-10001798
  product_name   VARCHAR(255)  NOT NULL,
  category_id    INT           NOT NULL,
  PRIMARY KEY (product_key),
  UNIQUE KEY uq_products_id_name (product_id, product_name),
  KEY idx_products_category (category_id),
  CONSTRAINT fk_products_category
    FOREIGN KEY (category_id) REFERENCES categories (category_id)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- 5. orders : one row per Order ID (an order can contain many products)
--    The shipping location lives on the ORDER because the same customer
--    can place orders from different cities.
-- ---------------------------------------------------------------------
CREATE TABLE orders (
  order_id      VARCHAR(20)  NOT NULL,            -- e.g. CA-2016-152156
  order_date    DATE         NOT NULL,
  ship_date     DATE         NOT NULL,
  ship_mode     VARCHAR(30)  NOT NULL,
  customer_id   VARCHAR(20)  NOT NULL,
  country       VARCHAR(50)  NOT NULL,
  city          VARCHAR(100) NOT NULL,
  state         VARCHAR(50)  NOT NULL,
  postal_code   VARCHAR(10)  NULL,
  region_id     INT          NOT NULL,
  PRIMARY KEY (order_id),
  KEY idx_orders_order_date (order_date),         -- date range filters, monthly trends
  KEY idx_orders_customer (customer_id),
  KEY idx_orders_region (region_id),
  KEY idx_orders_state_city (state, city),
  CONSTRAINT fk_orders_customer
    FOREIGN KEY (customer_id) REFERENCES customers (customer_id),
  CONSTRAINT fk_orders_region
    FOREIGN KEY (region_id) REFERENCES regions (region_id)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- 6. order_items : one row per line of the CSV (Row ID 1..9994)
--    This is where the money lives: sales, quantity, discount, profit.
-- ---------------------------------------------------------------------
CREATE TABLE order_items (
  row_id        INT            NOT NULL,          -- original "Row ID" from the CSV
  order_id      VARCHAR(20)    NOT NULL,
  product_key   INT            NOT NULL,
  sales         DECIMAL(12,4)  NOT NULL,
  quantity      INT            NOT NULL,
  discount      DECIMAL(5,2)   NOT NULL,
  profit        DECIMAL(12,4)  NOT NULL,
  PRIMARY KEY (row_id),
  KEY idx_items_order (order_id),
  KEY idx_items_product (product_key),
  KEY idx_items_sales (sales),                    -- "sort by sales"
  KEY idx_items_profit (profit),                  -- "sort by profit"
  CONSTRAINT fk_items_order
    FOREIGN KEY (order_id) REFERENCES orders (order_id),
  CONSTRAINT fk_items_product
    FOREIGN KEY (product_key) REFERENCES products (product_key)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Staging table: an exact, untyped copy of the CSV.
-- The CSV is loaded here first (all text), then 02_import.sql copies the
-- cleaned values into the 6 real tables above.
-- ---------------------------------------------------------------------
CREATE TABLE staging_superstore (
  row_id         VARCHAR(20),
  order_id       VARCHAR(30),
  order_date     VARCHAR(20),
  ship_date      VARCHAR(20),
  ship_mode      VARCHAR(50),
  customer_id    VARCHAR(30),
  customer_name  VARCHAR(150),
  segment        VARCHAR(50),
  country        VARCHAR(80),
  city           VARCHAR(120),
  state          VARCHAR(80),
  postal_code    VARCHAR(20),
  region         VARCHAR(50),
  product_id     VARCHAR(40),
  category       VARCHAR(80),
  sub_category   VARCHAR(80),
  product_name   VARCHAR(300),
  sales          VARCHAR(40),
  quantity       VARCHAR(20),
  discount       VARCHAR(20),
  profit         VARCHAR(40)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Application user for Spring Boot.
-- It may only READ (SELECT) data: the dashboard never changes anything.
-- Change the password here AND in backend application.properties if you like.
-- ---------------------------------------------------------------------
CREATE USER IF NOT EXISTS 'sales_app'@'localhost' IDENTIFIED BY 'SalesApp@2026';
GRANT SELECT ON superstore_db.* TO 'sales_app'@'localhost';
FLUSH PRIVILEGES;

SHOW TABLES;
