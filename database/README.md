# Database: MySQL 8

This folder holds everything that lives inside MySQL: the schema, the CSV import and the analytics queries. Run the scripts **in number order** in MySQL Workbench.

| File | What it does | When to run |
|---|---|---|
| `01_schema.sql` | Creates `superstore_db`, the 6 tables, keys, indexes, a staging table and the read-only user `sales_app` | Once (re-running drops and rebuilds everything) |
| `02_import.sql` | Loads the CSV into staging, cleans it, fills the 6 tables, prints checks | After 01, and any time you want a fresh import |
| `03_analytics_queries.sql` | The 15 practice queries + 2 bonus queries, each explained | Whenever you want to learn or test SQL |

---

## 1. The dataset

Kaggle: *Superstore Dataset (final)*, <https://www.kaggle.com/datasets/vivek468/superstore-dataset-final>

- 9,994 rows, 21 columns, US retail orders from 2014-01-03 to 2017-12-30.
- **One row = one product inside an order** (an order line), not one order. An order with 3 products has 3 rows. This is why "number of orders" is always `COUNT(DISTINCT order_id)`.
- Money columns: `Sales` (revenue of the line after discount), `Profit` (can be negative), `Discount` (0–0.8), `Quantity`.

---

## 2. Schema design

The flat CSV is split into 6 tables so that each fact is stored once:

```
 regions (4)          categories (17)
 ───────────          ───────────────────────
 region_id PK         category_id PK
 region_name UQ       category_name, sub_category  UQ(pair)
      ▲                      ▲
      │ FK                   │ FK
 orders (5,009)        products (~1,890)
 ──────────────────    ─────────────────────────
 order_id PK           product_key PK  (surrogate)
 order_date  [idx]     product_id      (original ID)
 ship_date             product_name    UQ(id, name)
 ship_mode             category_id FK  [idx]
 customer_id FK [idx]        ▲
 country, city, state        │ FK
 postal_code                 │
 region_id FK [idx]          │
      ▲                      │
      │ FK                   │
 order_items (9,994) ────────┘
 ─────────────────────────
 row_id PK (original Row ID)
 order_id FK [idx]
 product_key FK [idx]
 sales [idx], quantity, discount, profit [idx]

 customers (793) ◄── FK orders.customer_id
 ───────────────
 customer_id PK, customer_name [idx], segment [idx]
```

### Design decisions, in plain English

| Decision | Why |
|---|---|
| **Location (city, state, postal code, region) is on `orders`, not `customers`** | In the data the same customer ships to different cities, so the location belongs to the order. |
| **`products` uses a surrogate key `product_key`** | About 30 original Product IDs are reused for two different product names. Making `product_id` the primary key would lose one of them; the surrogate key preserves every original (ID, name) pair. |
| **`categories` stores the (category, sub-category) pair** | There are only 17 pairs, and every sub-category belongs to one category. One small table is simpler than two. |
| **`order_items.row_id` keeps the CSV's Row ID** | You can always trace a database row back to the original file. |
| **`DECIMAL(12,4)` for money** | Exact arithmetic. `FLOAT` would give rounding errors in `SUM()`. |
| **Indexes** on `order_date`, foreign keys, `customer_name`, `sales`, `profit` | These are exactly the columns used in `WHERE`, `JOIN` and `ORDER BY` by the dashboard. |
| **`sales_app` user with `SELECT` only** | The dashboard never writes data, so the backend is given read access only (least privilege). |

---

## 3. Importing the CSV

### Method A: `LOAD DATA INFILE` (used by `02_import.sql`)

1. In Workbench, find the folder MySQL may read from:
   ```sql
   SHOW VARIABLES LIKE 'secure_file_priv';
   ```
   Usually `C:\ProgramData\MySQL\MySQL Server 8.0\Uploads\`.
2. Copy `Sample - Superstore.csv` there and rename it to `superstore.csv`.
3. Run `02_import.sql` as `root`.

### What the import script does

| Step | SQL used | Purpose |
|---|---|---|
| 1 | `LOAD DATA INFILE ... CHARACTER SET latin1 ... IGNORE 1 LINES` | Copy every CSV line into `staging_superstore` as text |
| 2 | `UPDATE ... TRIM()`, `STR_TO_DATE()`, `DATE_FORMAT()` | Trim spaces and turn `11/8/2016` into `2016-11-08` |
| 3 | `INSERT ... SELECT DISTINCT` | Fill `regions` and `categories` |
| 3 | `INSERT ... SELECT ... GROUP BY customer_id` | One row per customer |
| 3 | `INSERT ... GROUP BY product_id, product_name` | One row per product |
| 4 | `INSERT ... GROUP BY order_id` | One row per order |
| 5 | `INSERT ... JOIN products` | One row per CSV line, linked to its product key |
| 6 | `COUNT(*)`, `SUM()` | Prove nothing was lost |

### Expected check results

| Table | Rows |
|---|---|
| regions | 4 |
| categories | 17 |
| customers | 793 |
| orders | 5,009 |
| order_items | 9,994 |
| products | ≈ 1,890 (1,862 unique Product IDs) |

Total sales ≈ **2,297,200.86**, total profit ≈ **286,397.02**, total quantity **37,873**.

### Import problems

| Error / symptom | Fix |
|---|---|
| `Error 1290: --secure-file-priv option` | The file is not in the `secure_file_priv` folder, or the path in the script differs. Fix the path in `02_import.sql` (use forward slashes `/`). |
| `Error 29: File not found` | The file name is not exactly `superstore.csv`. Windows may hide `.csv`, so the file could really be `superstore.csv.csv`. |
| `staged_rows` is 1 | The file uses old Mac line endings. Change `LINES TERMINATED BY '\n'` to `'\r'`. |
| Names like `Ã©` | The file is UTF-8, not Windows-1252: change `CHARACTER SET latin1` to `utf8mb4`. |
| `bad_dates` is not 0 | Look at the values: `SELECT order_date FROM staging_superstore LIMIT 5;` and adjust the `STR_TO_DATE` format. |
| `Error 1175: safe update mode` | Keep the `SET SQL_SAFE_UPDATES = 0;` line at the top of the script. |

### Method B: MySQL Workbench import wizard (alternative)

Right-click `staging_superstore` → *Table Data Import Wizard* → pick the CSV → map the columns. Then run only **from STEP 2 onward** in `02_import.sql`. It is slower (about 1–2 minutes for 10K rows) but needs no special folder.

---

## 4. The analytics queries (`03_analytics_queries.sql`)

| # | Question | Key idea |
|---|---|---|
| 1 | Total revenue | `SUM(sales)` |
| 2 | Total profit | `SUM(profit)`; losses are negative numbers |
| 3 | Total orders | `COUNT(DISTINCT order_id)`. `COUNT(*)` on order_items would wrongly give 9,994 |
| 4 | Monthly sales | `DATE_FORMAT(order_date,'%Y-%m')` + `GROUP BY` |
| 5 | Category-wise sales | 3-table `JOIN` + `GROUP BY category_name` |
| 6 | Region-wise sales | region lives on `orders`, so join `order_items → orders → regions` |
| 7 | Top 10 products | `GROUP BY product` + `ORDER BY revenue DESC LIMIT 10` |
| 8 | Top 10 customers | same idea, grouped by customer |
| 9 | Highest-profit products | `ORDER BY profit DESC` |
| 10 | Lowest-profit products | `ORDER BY profit ASC` (biggest losses first) |
| 11 | Average order value | `SUM(sales) / COUNT(DISTINCT order_id)`. `AVG(sales)` would be the average *line*, not order |
| 12 | Sales between two dates | `WHERE order_date BETWEEN '2017-01-01' AND '2017-03-31'` (uses the date index) |
| 13 | Sales by segment | `GROUP BY customers.segment` |
| 14 | Sales sorted descending | `ORDER BY oi.sales DESC LIMIT 20` |
| 15 | Paginated orders | `LIMIT size OFFSET page × size`, plus a matching `COUNT(*)` for the page count |
| bonus | Year-over-year growth | window function `LAG(sales) OVER (ORDER BY year)` |
| bonus | `EXPLAIN` | shows MySQL using `idx_orders_order_date` |

### Pagination formula

```
page numbers start at 0
OFFSET = page × size
page 0 → rows 1–10   (OFFSET 0)
page 1 → rows 11–20  (OFFSET 10)
page 2 → rows 21–30  (OFFSET 20)
totalPages = CEIL(totalRows / size)
```

### Profit margin and growth formulas used everywhere

```
profit margin % = SUM(profit) / SUM(sales) × 100
growth %        = (this period sales − previous period sales) / previous period sales × 100
```
