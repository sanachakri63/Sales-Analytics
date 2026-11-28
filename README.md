# Superstore Sales Analytics Dashboard

A full-stack sales analytics and order management dashboard built with **Angular 22**, **Spring Boot 4** and **MySQL 8**, using the Kaggle *Sample Superstore* dataset (9,994 order lines, 2014–2017).

```
Angular (port 4200)  ──HTTP GET──►  Spring Boot REST API (port 8080)  ──SQL──►  MySQL 8 (port 3306)
        ▲                                        │                                      │
        └─────────────── JSON ◄──────────────────┴────────────── rows ◄─────────────────┘
```

The backend is deliberately thin. **All aggregation, filtering, sorting and pagination happen in MySQL** (`SUM`, `COUNT(DISTINCT)`, `GROUP BY`, `ORDER BY`, `LIMIT/OFFSET`, window functions). Java validates the request, runs the query and returns JSON. Angular only displays the results: no dashboard number is hard-coded.

---

## 1. Project structure

```
sales-analytics/
├── README.md                ← you are here (overview, setup, API reference)
├── database/                ← MySQL scripts            → see database/README.md
│   ├── 01_schema.sql            tables, keys, indexes, read-only app user
│   ├── 02_import.sql            CSV → staging table → 6 normalized tables
│   └── 03_analytics_queries.sql the 15 explained practice queries
├── backend/                 ← Spring Boot REST API     → see backend/README.md
│   ├── pom.xml, mvnw, mvnw.cmd
│   └── src/main/java/com/salesanalytics/
│       ├── controller/  service/  repository/  entity/  dto/  config/  exception/
└── frontend/                ← Angular dashboard        → see frontend/README.md
    └── src/app/
        ├── core/   (models, services, loading helper)
        ├── shared/ (chart, panel, KPI card, pagination, formatting)
        └── pages/  (dashboard, orders, products, customers, regional-analytics, sales-analytics)
```

Each part has its own README with file-by-file explanations. **frontend/README.md describes every chart.**

---

## 2. Software you need (Windows)

| Software | Version | Check it with |
|---|---|---|
| Java JDK | 17 or newer (21 LTS recommended) | `java -version` |
| Node.js | 20.19+ / 22 / 24 LTS | `node -v` |
| Angular CLI | 22 | `ng version` |
| MySQL Server | 8.0+ | MySQL Workbench connects |
| MySQL Workbench | 8.0 | – |
| Postman | any | – |
| IntelliJ IDEA Community or VS Code | any | – |

You do **not** need to install Maven: the backend ships with the Maven wrapper (`mvnw.cmd`), which downloads Maven automatically.

---

## 3. Run it: step by step

### Step A: Database (once)

1. Download the CSV from Kaggle: <https://www.kaggle.com/datasets/vivek468/superstore-dataset-final> (file `Sample - Superstore.csv`).
2. Open **MySQL Workbench** and connect as `root`.
3. Open `database/01_schema.sql` and run it (⚡ button). This creates `superstore_db`, the 6 tables and the read-only user `sales_app`.
4. Copy the CSV to `C:\ProgramData\MySQL\MySQL Server 8.0\Uploads\` and **rename it to `superstore.csv`**.
   (ProgramData is hidden: type the path into the File Explorer address bar.)
5. Open `database/02_import.sql` and run it. The last result grids should show **9,994 order items, 5,009 orders, 793 customers** and total sales of about **$2,297,200.86**.

Full details and troubleshooting: [database/README.md](database/README.md).

### Step B: Backend

Run this in PowerShell, from the `backend` folder:

```powershell
cd sales-analytics\backend
```

```powershell
.\mvnw.cmd spring-boot:run
```

Wait for `Tomcat started on port 8080`. Then open <http://localhost:8080/api/dashboard/kpis> in a browser: you should see JSON with `totalRevenue`.

(In IntelliJ: *File → Open → backend/pom.xml*, then run `SalesAnalyticsApplication`.)

### Step C: Frontend

Run these from the `frontend` folder, in a second terminal:

```powershell
cd sales-analytics\frontend
```

```powershell
npm install
```

```powershell
npm start
```

Open <http://localhost:4200>. The Overview page loads its KPIs and charts from the backend.

---

## 4. How one request travels through the system

Example: on the Orders page the user chooses **Sort by: Sales**, **High→Low**.

| # | Where | What happens |
|---|---|---|
| 1 | Angular `orders.component.ts` | `setSort('sales','desc')` updates the `query` signal |
| 2 | Angular `loadable.ts` | `loadableOnChange` notices the change and calls `OrderService.getOrders(query)` |
| 3 | Angular `HttpClient` | sends `GET http://localhost:8080/api/orders?sortBy=sales&direction=desc&page=0&size=10` |
| 4 | Spring `CorsConfig` | allows the call because it comes from `http://localhost:4200` |
| 5 | Spring `OrderController` | reads the query parameters with `@RequestParam` |
| 6 | Spring `OrderService` | checks `sortBy` against the allow-list (`sales → oi.sales`), `direction` must be asc/desc, page ≥ 0, size 1–100 |
| 7 | Spring `ListingRepository` | builds `... ORDER BY oi.sales DESC, oi.row_id ASC LIMIT 10 OFFSET 0` with bound parameters, plus a `COUNT(*)` |
| 8 | MySQL | sorts, filters and returns only 10 rows (and the total count) |
| 9 | Spring | maps rows to `OrderRow` records, wraps them in `PageResponse`, Jackson converts it to JSON |
| 10 | Angular | the `orders` signal receives the JSON; the table and pagination re-render |

The Orders page displays the exact request URL under the table, so you can watch this happen.

---

## 5. REST API reference

Base URL: `http://localhost:8080/api`. All endpoints are `GET` and return JSON.

### Dashboard
| Endpoint | Parameters | Returns |
|---|---|---|
| `/dashboard/kpis` | – | totalRevenue, totalProfit, totalOrders, totalCustomers, totalProducts, totalQuantity, averageOrderValue |
| `/dashboard/monthly-sales` | – | `[{month:"2017-03", sales, profit, orders}]` |
| `/dashboard/category-sales` | – | `[{category, sales, profit, quantity, orders, profitMargin}]` |
| `/dashboard/subcategory-sales` | – | `[{category, subCategory, sales, profit, quantity, profitMargin}]` |
| `/dashboard/region-sales` | – | `[{region, sales, profit, orders, customers, profitMargin, salesRank}]` |
| `/dashboard/top-products` | `limit` (1–50, default 10) | `[{productId, productName, category, subCategory, revenue, profit, unitsSold, orders}]` |
| `/dashboard/top-customers` | `limit` | `[{customerId, customerName, segment, revenue, profit, orders}]` |

### Orders
| Endpoint | Parameters |
|---|---|
| `/orders` | `orderId` (contains), `customerName` (contains), `region`, `category`, `startDate`, `endDate` (yyyy-MM-dd), `sortBy` = `orderDate`\|`shipDate`\|`orderId`\|`customerName`\|`sales`\|`quantity`\|`discount`\|`profit`, `direction` = `asc`\|`desc`, `page` (from 0), `size` (1–100) |

Response: `{content:[OrderRow...], page, size, totalElements, totalPages, first, last}`

### Products
| Endpoint | Parameters |
|---|---|
| `/products` | `search`, `category`, `subCategory`, `sortBy` = `revenue`\|`profit`\|`unitsSold`\|`orders`\|`productName`, `direction`, `page`, `size` |
| `/products/summary` | – |
| `/products/best-selling` | `limit` (by units sold) |
| `/products/top-revenue` | `limit` |
| `/products/top-profit` | `limit` |
| `/products/lowest-profit` | `limit` |
| `/products/category-performance` | – |
| `/products/subcategory-performance` | – |

### Customers
| Endpoint | Parameters |
|---|---|
| `/customers` | `search`, `segment`, `sortBy` = `revenue`\|`profit`\|`orders`\|`unitsSold`\|`customerName`, `direction`, `page`, `size` |
| `/customers/summary` | – |
| `/customers/top` | `limit` |
| `/customers/segment-sales` | – |

### Regions
| Endpoint | Parameters |
|---|---|
| `/regions/performance` | – (revenue, profit, margin, rank per region) |
| `/regions/states` | `region` (optional), `limit` (default 15) |
| `/regions/cities` | `region`, `state` (both optional), `limit` |

### Sales
| Endpoint | Parameters |
|---|---|
| `/sales/daily` | `startDate`, `endDate` (default: last 90 days of data, max 800 days) |
| `/sales/monthly` | – (each row includes `growthPercent` vs previous month) |
| `/sales/quarterly` | – |
| `/sales/yearly` | – |
| `/sales/summary` | `startDate`, `endDate` (**required**) |

### Filters
| Endpoint | Returns |
|---|---|
| `/filters` | regions, categories, subCategories, segments, minOrderDate, maxOrderDate |

### Errors
Every error returns the same JSON shape:

```json
{ "timestamp": "2026-11-28T20:15:02", "status": 400, "error": "Bad Request",
  "message": "sortBy must be one of [orderDate, shipDate, orderId, customerName, sales, quantity, discount, profit]",
  "path": "/api/orders" }
```

| Status | When |
|---|---|
| 400 | bad `sortBy`/`direction`, page < 0, size > 100, limit > 50, wrong date format, startDate after endDate, missing required date |
| 404 | unknown URL |
| 500 | MySQL is down / wrong password (details are written to the backend console only) |

---

## 6. Testing with Postman

Create a collection with these requests and check the results:

| Request | Expected |
|---|---|
| `GET localhost:8080/api/dashboard/kpis` | 200, totalOrders = 5009 |
| `GET localhost:8080/api/orders?sortBy=sales&direction=desc&size=5` | 200, first row has the largest sales (about $22,638) |
| `GET localhost:8080/api/orders?region=West&category=Technology&page=2` | 200, every row is West + Technology, `page: 2` |
| `GET localhost:8080/api/orders?startDate=2017-01-01&endDate=2017-01-31` | 200, all orderDate values in January 2017 |
| `GET localhost:8080/api/orders?sortBy=hacker` | **400** with an allow-list message |
| `GET localhost:8080/api/orders?startDate=31-01-2017` | **400** "expected format yyyy-MM-dd" |
| `GET localhost:8080/api/sales/yearly` | 200, 4 rows; the first has `growthPercent: null` |

Backend unit tests (no database needed), run from the `backend` folder:

```powershell
.\mvnw.cmd test
```

---

## 7. Troubleshooting

| Symptom | Cause | Fix |
|---|---|---|
| Red "Cannot reach the backend" banners in Angular | Spring Boot not running | start the backend (Step B) |
| Backend log: `Access denied for user 'sales_app'` | 01_schema.sql not run, or you changed the password | re-run 01_schema.sql or set the `DB_PASSWORD` environment variable |
| Backend log: `Communications link failure` | MySQL service stopped | Windows *Services* → start **MySQL80** |
| `Error 1290 ... --secure-file-priv` during import | CSV is not in the Uploads folder | run `SHOW VARIABLES LIKE 'secure_file_priv';` and copy the file there |
| `Port 8080 was already in use` | another app uses 8080 | change `server.port` in application.properties **and** `API_BASE_URL` in `frontend/src/app/core/api.config.ts` |
| Browser console: CORS error | Angular runs on a different port than 4200 | add that origin to `app.cors.allowed-origins` |

---

## 8. Resume-ready description

**Sales Analytics & Order Management Dashboard** (Angular 22, Spring Boot 4, Java 17, MySQL 8, Chart.js, Bootstrap 5)

- Built a full-stack analytics dashboard over the 10K-row Superstore dataset, with 6 modules (Overview, Orders, Products, Customers, Regions, Sales) and 30+ interactive Chart.js visualizations.
- Designed a normalized MySQL schema (orders, order_items, customers, products, categories, regions) with foreign keys and indexes. Wrote an idempotent CSV import pipeline using a staging table and data-cleaning SQL.
- Implemented 30+ REST endpoints in Spring Boot with Spring Data JPA native queries. All aggregation (SUM, COUNT DISTINCT, GROUP BY, window functions such as LAG and RANK) runs in SQL, and every response is a DTO.
- Delivered server-side search, multi-filter, sorting and LIMIT/OFFSET pagination. Blocked SQL injection through bound parameters and an allow-list for dynamic ORDER BY columns.
- Built a reactive Angular frontend with standalone components, signals and RxJS (`switchMap` request cancellation, debounced search), plus reusable chart, panel, KPI and pagination components with loading, empty and error states.
- Added global exception handling with consistent JSON error responses, CORS configuration, a least-privilege read-only database user and unit tests for request validation.
