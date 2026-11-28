# Backend: Spring Boot REST API

A deliberately **minimal** Spring Boot 4 application. Its only jobs are to:

1. receive HTTP requests from Angular,
2. read and validate the request parameters,
3. run SQL against MySQL (Spring Data JPA, mostly native queries),
4. return the result as JSON,
5. turn errors into clean HTTP status codes.

All calculations (sums, counts, averages, growth, ranking, sorting, paging) are done **by MySQL**, not by Java.

---

## 1. Run it

Run these from the `backend` folder:

```powershell
.\mvnw.cmd spring-boot:run
```

```powershell
.\mvnw.cmd test
```

- The first run downloads Maven and all libraries (a few minutes, once).
- Ready when the log shows `Tomcat started on port 8080`.
- Every SQL statement is printed in the console (`spring.jpa.show-sql=true`), so you can see what each API call runs.

IntelliJ: *File → Open → `backend/pom.xml`* → open `SalesAnalyticsApplication.java` → click ▶.

---

## 2. Configuration: `src/main/resources/application.properties`

| Property | Value | Meaning |
|---|---|---|
| `server.port` | 8080 | where the API listens |
| `spring.datasource.url` | `jdbc:mysql://localhost:3306/superstore_db?...` | which database |
| `spring.datasource.username` | `${DB_USERNAME:sales_app}` | uses the env var `DB_USERNAME`, otherwise `sales_app` |
| `spring.datasource.password` | `${DB_PASSWORD:SalesApp@2026}` | same idea; the user is created by `database/01_schema.sql` |
| `spring.jpa.hibernate.ddl-auto` | none | Hibernate never touches the tables; the SQL scripts own the schema |
| `spring.jpa.open-in-view` | false | the DB connection is released as soon as the service returns |
| `spring.jpa.show-sql` | true | print every SQL statement (learning aid) |
| `app.cors.allowed-origins` | `http://localhost:4200` | which frontend may call the API |

To use your root account temporarily, run this in PowerShell from the `backend` folder:

```powershell
$env:DB_USERNAME="root"; $env:DB_PASSWORD="your-root-password"; .\mvnw.cmd spring-boot:run
```

---

## 3. How Spring Boot talks to MySQL

```
Controller ──► Service ──► Repository ──► Hibernate / JDBC ──► MySQL Connector/J ──► MySQL
   (HTTP)     (validate)    (SQL text)       (sends SQL)           (driver)            (runs it)
```

- **`spring-boot-starter-data-jpa`** brings Hibernate and HikariCP (a pool of open DB connections).
- **`mysql-connector-j`** is the driver that speaks MySQL's network protocol.
- At startup Spring reads `spring.datasource.*`, opens a connection pool, and creates an implementation for every repository interface.
- A repository method annotated with `@Query(value = "...", nativeQuery = true)` sends that exact SQL to MySQL. Each column alias (`AS totalRevenue`) is copied into the matching getter of the result interface (`getTotalRevenue()`).
- Jackson converts the returned Java objects to JSON (`BigDecimal` → number, `LocalDate` → `"2017-03-15"`).

---

## 4. Folder structure and every file

```
src/main/java/com/salesanalytics/
├── SalesAnalyticsApplication.java
├── config/
│   └── CorsConfig.java
├── controller/
│   ├── DashboardController.java     /api/dashboard/*
│   ├── OrderController.java         /api/orders
│   ├── ProductController.java       /api/products/*
│   ├── CustomerController.java      /api/customers/*
│   ├── RegionalController.java      /api/regions/*
│   ├── SalesController.java         /api/sales/*
│   └── FilterController.java        /api/filters
├── service/
│   ├── DashboardService.java  OrderService.java  ProductService.java
│   ├── CustomerService.java   RegionalService.java  SalesService.java  FilterService.java
│   ├── RequestValidator.java        shared parameter checks
│   └── SortOptions.java             ORDER BY allow-lists
├── repository/
│   ├── DashboardRepository.java          native SQL: KPIs, trends, top-10s
│   ├── ProductAnalyticsRepository.java   native SQL: product rankings & summary
│   ├── CustomerAnalyticsRepository.java  native SQL: customer summary & segments
│   ├── RegionalAnalyticsRepository.java  native SQL: states & cities
│   ├── SalesAnalyticsRepository.java     native SQL: daily/monthly/quarterly/yearly + LAG growth
│   ├── LookupRepository.java             JPQL: dropdown values, min/max dates
│   └── ListingRepository.java            dynamic SQL: paged orders / products / customers
├── entity/
│   ├── Region.java  Category.java  Customer.java  Product.java  SalesOrder.java  OrderItem.java
├── dto/
│   ├── (interfaces) KpiSummary, MonthlyTrend, CategorySales, SubCategorySales, RegionSales,
│   │   TopProduct, TopCustomer, SegmentSales, StateSales, CitySales, PeriodSales,
│   │   DateRangeSummary, ProductSummary, CustomerSummary
│   └── (records)    OrderRow, ProductRow, CustomerRow, PageResponse<T>, OrderFilter,
│                    FilterOptions, CategoryOption
└── exception/
    ├── BadRequestException.java
    ├── ErrorResponse.java
    └── GlobalExceptionHandler.java
src/test/java/com/salesanalytics/RequestValidatorTest.java
```

### Layer by layer

| Layer | Responsibility | Rule followed here |
|---|---|---|
| **controller** | Map URLs (`@GetMapping`), read `@RequestParam`s with defaults, return DTOs | no logic, one line per method |
| **service** | Validate input (`RequestValidator`), choose the repository method, mark read-only transactions | no maths, no loops over data |
| **repository** | Hold the SQL | all aggregation lives here |
| **entity** | Java classes that mirror the 6 tables (`@Entity`, `@Table`, `@ManyToOne`) | used by JPQL lookups; never sent to Angular |
| **dto** | Exactly the fields Angular needs | interface projections for fixed queries, records for paged rows |
| **config** | CORS | – |
| **exception** | Turn exceptions into JSON + HTTP status | – |

### Important files explained

**`SalesAnalyticsApplication.java`**: `@SpringBootApplication` turns on component scanning and auto-configuration; `main()` starts Tomcat.

**`CorsConfig.java`**: the browser blocks calls from `localhost:4200` to `localhost:8080` (different origins) unless the server allows them. This class allows `GET` on `/api/**` for the configured origins.

**`DashboardRepository.java`** (and the other `*AnalyticsRepository` files): they extend Spring Data's `Repository<OrderItem, Integer>` and contain only `@Query(nativeQuery = true)` methods. For example, the KPI query computes all seven numbers in one round trip:

```sql
SELECT ROUND(SUM(oi.sales), 2)                               AS totalRevenue,
       ROUND(SUM(oi.profit), 2)                              AS totalProfit,
       COUNT(DISTINCT oi.order_id)                           AS totalOrders,
       COUNT(DISTINCT o.customer_id)                         AS totalCustomers,
       COUNT(DISTINCT oi.product_key)                        AS totalProducts,
       SUM(oi.quantity)                                      AS totalQuantity,
       ROUND(SUM(oi.sales) / COUNT(DISTINCT oi.order_id), 2) AS averageOrderValue
FROM order_items oi
JOIN orders o ON o.order_id = oi.order_id
```

**`SalesAnalyticsRepository.java`**: growth is calculated in SQL with the `LAG()` window function:

```sql
SELECT t.period, t.sales,
       ROUND((t.sales - LAG(t.sales) OVER (ORDER BY t.period))
             / LAG(t.sales) OVER (ORDER BY t.period) * 100, 2) AS growthPercent
FROM ( SELECT DATE_FORMAT(o.order_date, '%Y-%m') AS period, ROUND(SUM(oi.sales), 2) AS sales ...
       GROUP BY period ) t
ORDER BY t.period
```

**`ListingRepository.java`**: the orders, products and customers tables have optional filters and user-chosen sorting, so their SQL is assembled at runtime with the JPA `EntityManager`:

- each filter that has a value appends `AND column = :param` and binds the value as a **parameter** (never concatenated);
- `LIKE` searches escape `%` and `_` typed by the user;
- the `ORDER BY` column comes from `SortOptions` (already validated);
- it runs the page query (`LIMIT :limit OFFSET :offset`) and a `COUNT(*)` query, and returns a `PageResponse`.

**`SortOptions.java` + `RequestValidator.resolveSortColumn()`**: column names cannot be bound as SQL parameters, so dynamic sorting is a classic SQL-injection hole. The fix is an allow-list: Angular sends a *key* (`sales`), and the service translates it to a known column (`oi.sales`). Anything else, such as `sales; DROP TABLE orders`, gets HTTP 400 before any SQL runs.

**`LookupRepository.java`**: JPQL examples (they use entity and field names instead of tables), including a constructor expression: `SELECT new com.salesanalytics.dto.CategoryOption(c.categoryName, c.subCategory) FROM Category c`.

**`GlobalExceptionHandler.java`** (`@RestControllerAdvice`):

| Exception | HTTP | Example message |
|---|---|---|
| `BadRequestException` | 400 | `direction must be 'asc' or 'desc'` |
| `MethodArgumentTypeMismatchException` | 400 | `Invalid value 'abc' for parameter 'page'` |
| `MissingServletRequestParameterException` | 400 | `Missing required parameter 'startDate'` |
| `NoResourceFoundException` | 404 | `No endpoint /api/unknown` |
| `DataAccessException` | 500 | generic message; the full stack trace goes to the console |
| anything else | 500 | `Unexpected server error.` |

**`RequestValidatorTest.java`**: 6 fast unit tests: allow-list translation, SQL-injection rejection, direction, paging limits, date order, and a check that a projection serializes to the camelCase JSON Angular expects.

---

## 5. Endpoints → SQL summary

| Endpoint | Main SQL technique |
|---|---|
| `/api/dashboard/kpis` | `SUM`, `COUNT(DISTINCT)`, division for AOV |
| `/api/dashboard/monthly-sales` | `DATE_FORMAT` + `GROUP BY` |
| `/api/dashboard/category-sales` | 3-table `JOIN` + `GROUP BY` + margin |
| `/api/dashboard/subcategory-sales` | `GROUP BY category, sub_category` |
| `/api/dashboard/region-sales`, `/api/regions/performance` | `GROUP BY region` + `RANK() OVER` |
| `/api/dashboard/top-products`, `/api/products/top-revenue` | `ORDER BY revenue DESC LIMIT :limit` |
| `/api/products/best-selling` | `ORDER BY unitsSold DESC` |
| `/api/products/top-profit` / `lowest-profit` | `ORDER BY profit DESC / ASC` |
| `/api/products/summary` | scalar sub-queries + `HAVING SUM(profit) < 0` |
| `/api/customers/summary` | aggregate over a per-customer sub-query |
| `/api/customers/segment-sales` | `GROUP BY segment` |
| `/api/regions/states`, `/cities` | optional filters `(:region IS NULL OR ...)` |
| `/api/sales/daily|monthly|quarterly|yearly` | `GROUP BY period` + `LAG()` growth |
| `/api/sales/summary` | `WHERE order_date BETWEEN :start AND :end` |
| `/api/orders`, `/api/products`, `/api/customers` | dynamic `WHERE` + allow-listed `ORDER BY` + `LIMIT/OFFSET` + `COUNT(*)` |
| `/api/filters` | JPQL `DISTINCT`, `MIN`, `MAX` |

Full parameter list: see the main [README](../README.md#5-rest-api-reference).

---

## 6. Common startup errors

| Log message | Root cause | Fix |
|---|---|---|
| `Access denied for user 'sales_app'@'localhost'` | user not created / wrong password | run `database/01_schema.sql` or set `DB_PASSWORD` |
| `Unknown database 'superstore_db'` | schema script not run | run `01_schema.sql` |
| `Communications link failure` | MySQL service not running | start the **MySQL80** Windows service |
| API returns `null` totals / empty lists | tables exist but the CSV import was not run | run `02_import.sql` |
| `Port 8080 was already in use` | another program uses the port | change `server.port` (and the Angular `API_BASE_URL`) |
| `release version 17 not supported` | JDK older than 17 | install JDK 17+ and set `JAVA_HOME` |
