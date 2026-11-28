-- =====================================================================
-- 03_analytics_queries.sql
-- The 15 practice queries. Run them one at a time in MySQL Workbench
-- (put the cursor inside a query and press Ctrl+Enter).
-- The backend uses these same queries (see backend/.../repository).
--
-- Golden rule for the Superstore data:
--   one CSV row = one ORDER ITEM, not one order.
--   An order with 3 products has 3 rows in order_items.
--   So "number of orders" must be COUNT(DISTINCT order_id), never COUNT(*).
-- =====================================================================

USE superstore_db;

-- 1. TOTAL REVENUE ----------------------------------------------------
-- Add up the "sales" column of every order item.
SELECT ROUND(SUM(sales), 2) AS total_revenue
FROM order_items;

-- 2. TOTAL PROFIT -----------------------------------------------------
-- Profit can be negative for some items; SUM handles that.
SELECT ROUND(SUM(profit), 2) AS total_profit
FROM order_items;

-- 3. TOTAL NUMBER OF ORDERS -------------------------------------------
-- Correct: count each order once.
SELECT COUNT(*) AS total_orders FROM orders;
-- Same answer from the items table using DISTINCT:
SELECT COUNT(DISTINCT order_id) AS total_orders FROM order_items;
-- WRONG (counts items, gives 9994):  SELECT COUNT(*) FROM order_items;

-- 4. MONTHLY SALES ----------------------------------------------------
-- DATE_FORMAT turns 2016-11-08 into '2016-11', then GROUP BY puts
-- every item of the same month into one group.
SELECT DATE_FORMAT(o.order_date, '%Y-%m') AS month,
       ROUND(SUM(oi.sales), 2)           AS sales,
       ROUND(SUM(oi.profit), 2)          AS profit,
       COUNT(DISTINCT o.order_id)        AS orders
FROM order_items oi
JOIN orders o ON o.order_id = oi.order_id
GROUP BY month
ORDER BY month;

-- 5. CATEGORY-WISE SALES ----------------------------------------------
-- order_items -> products -> categories, then group by category name.
SELECT c.category_name           AS category,
       ROUND(SUM(oi.sales), 2)   AS sales,
       ROUND(SUM(oi.profit), 2)  AS profit,
       SUM(oi.quantity)          AS quantity
FROM order_items oi
JOIN products   p ON p.product_key = oi.product_key
JOIN categories c ON c.category_id = p.category_id
GROUP BY c.category_name
ORDER BY sales DESC;

-- 6. REGION-WISE SALES ------------------------------------------------
-- The region is stored on the order, so join order_items -> orders -> regions.
SELECT r.region_name               AS region,
       ROUND(SUM(oi.sales), 2)     AS sales,
       ROUND(SUM(oi.profit), 2)    AS profit,
       COUNT(DISTINCT o.order_id)  AS orders
FROM order_items oi
JOIN orders  o ON o.order_id  = oi.order_id
JOIN regions r ON r.region_id = o.region_id
GROUP BY r.region_name
ORDER BY sales DESC;

-- 7. TOP 10 PRODUCTS BY REVENUE ---------------------------------------
-- Group by product, sort biggest first, keep only 10 rows with LIMIT.
SELECT p.product_id,
       p.product_name,
       ROUND(SUM(oi.sales), 2)  AS revenue,
       SUM(oi.quantity)         AS units_sold
FROM order_items oi
JOIN products p ON p.product_key = oi.product_key
GROUP BY p.product_key, p.product_id, p.product_name
ORDER BY revenue DESC
LIMIT 10;

-- 8. TOP 10 CUSTOMERS BY REVENUE --------------------------------------
SELECT c.customer_id,
       c.customer_name,
       c.segment,
       ROUND(SUM(oi.sales), 2)     AS revenue,
       COUNT(DISTINCT o.order_id)  AS orders
FROM order_items oi
JOIN orders    o ON o.order_id    = oi.order_id
JOIN customers c ON c.customer_id = o.customer_id
GROUP BY c.customer_id, c.customer_name, c.segment
ORDER BY revenue DESC
LIMIT 10;

-- 9. HIGHEST-PROFIT PRODUCTS ------------------------------------------
SELECT p.product_name,
       ROUND(SUM(oi.profit), 2) AS profit,
       ROUND(SUM(oi.sales), 2)  AS revenue
FROM order_items oi
JOIN products p ON p.product_key = oi.product_key
GROUP BY p.product_key, p.product_name
ORDER BY profit DESC
LIMIT 10;

-- 10. LOWEST-PROFIT PRODUCTS (biggest losses) -------------------------
-- Same query, opposite sort direction (ASC = smallest first).
SELECT p.product_name,
       ROUND(SUM(oi.profit), 2) AS profit,
       ROUND(SUM(oi.sales), 2)  AS revenue
FROM order_items oi
JOIN products p ON p.product_key = oi.product_key
GROUP BY p.product_key, p.product_name
ORDER BY profit ASC
LIMIT 10;

-- 11. AVERAGE ORDER VALUE ---------------------------------------------
-- Total revenue divided by the number of DISTINCT orders.
-- (AVG(sales) would be the average ITEM value, which is a different number.)
SELECT ROUND(SUM(sales) / COUNT(DISTINCT order_id), 2) AS average_order_value
FROM order_items;

-- Same thing written as "average of order totals" with a subquery:
SELECT ROUND(AVG(order_total), 2) AS average_order_value
FROM (
  SELECT order_id, SUM(sales) AS order_total
  FROM order_items
  GROUP BY order_id
) t;

-- 12. SALES BETWEEN TWO DATES -----------------------------------------
-- BETWEEN includes both end dates. Uses the idx_orders_order_date index.
SELECT ROUND(SUM(oi.sales), 2)     AS sales,
       ROUND(SUM(oi.profit), 2)    AS profit,
       COUNT(DISTINCT o.order_id)  AS orders
FROM order_items oi
JOIN orders o ON o.order_id = oi.order_id
WHERE o.order_date BETWEEN '2017-01-01' AND '2017-03-31';

-- 13. SALES BY CUSTOMER SEGMENT ---------------------------------------
SELECT c.segment,
       ROUND(SUM(oi.sales), 2)       AS sales,
       ROUND(SUM(oi.profit), 2)      AS profit,
       COUNT(DISTINCT c.customer_id) AS customers
FROM order_items oi
JOIN orders    o ON o.order_id    = oi.order_id
JOIN customers c ON c.customer_id = o.customer_id
GROUP BY c.segment
ORDER BY sales DESC;

-- 14. SALES SORTED IN DESCENDING ORDER --------------------------------
-- The 20 biggest individual order lines.
SELECT oi.row_id, o.order_id, o.order_date, p.product_name, oi.sales
FROM order_items oi
JOIN orders   o ON o.order_id    = oi.order_id
JOIN products p ON p.product_key = oi.product_key
ORDER BY oi.sales DESC
LIMIT 20;

-- 15. PAGINATED ORDER RETRIEVAL ---------------------------------------
-- Page size 10. Page numbers start at 0.
--   OFFSET = page_number * page_size
--   page 0 -> OFFSET 0, page 1 -> OFFSET 10, page 2 -> OFFSET 20 ...
-- This is exactly what GET /api/orders?page=2&size=10 runs.
SELECT o.order_id, o.order_date, o.ship_date, c.customer_name, c.segment,
       r.region_name AS region, p.product_name, cat.category_name AS category,
       oi.sales, oi.quantity, oi.discount, oi.profit
FROM order_items oi
JOIN orders     o   ON o.order_id     = oi.order_id
JOIN customers  c   ON c.customer_id  = o.customer_id
JOIN regions    r   ON r.region_id    = o.region_id
JOIN products   p   ON p.product_key  = oi.product_key
JOIN categories cat ON cat.category_id = p.category_id
WHERE r.region_name = 'West'
ORDER BY o.order_date DESC, oi.row_id
LIMIT 10 OFFSET 20;

-- The matching "how many rows in total?" query, used for the page count:
SELECT COUNT(*) AS total_rows
FROM order_items oi
JOIN orders  o ON o.order_id  = oi.order_id
JOIN regions r ON r.region_id = o.region_id
WHERE r.region_name = 'West';

-- BONUS: YEAR-OVER-YEAR GROWTH with a window function (MySQL 8+) --------
-- LAG() looks at the previous row's value.
SELECT yr,
       sales,
       ROUND((sales - LAG(sales) OVER (ORDER BY yr)) / LAG(sales) OVER (ORDER BY yr) * 100, 2)
         AS growth_percent
FROM (
  SELECT YEAR(o.order_date) AS yr, ROUND(SUM(oi.sales), 2) AS sales
  FROM order_items oi
  JOIN orders o ON o.order_id = oi.order_id
  GROUP BY YEAR(o.order_date)
) y
ORDER BY yr;

-- BONUS: see how MySQL uses an index ------------------------------------
EXPLAIN SELECT * FROM orders WHERE order_date BETWEEN '2017-01-01' AND '2017-03-31';
