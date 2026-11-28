# Frontend: Angular dashboard

Angular 22 (standalone components, signals, zoneless change detection), Bootstrap 5 for layout, Chart.js 4 for charts. **Every number on screen comes from the Spring Boot API.** There is no hard-coded data.

---

## 1. Run it

Run these from the `frontend` folder:

```powershell
npm install
```

```powershell
npm start
```

Open <http://localhost:4200>. The backend must be running on port 8080. If it isn't, every card shows *"Cannot reach the backend at http://localhost:8080. Is Spring Boot running?"*

To make a production build:

```powershell
npx ng build
```

The output goes to `dist/frontend/`.

---

## 2. Folder structure and every file

```
src/
├── index.html, main.ts, styles.css        page shell, bootstrap, global look
└── app/
    ├── app.ts / app.html                   sidebar + top bar + <router-outlet>
    ├── app.config.ts                       provideRouter, provideHttpClient
    ├── app.routes.ts                       one lazy-loaded route per page
    ├── core/
    │   ├── api.config.ts                   API_BASE_URL + toHttpParams()
    │   ├── loadable.ts                     loading / error / data helper
    │   ├── models/analytics.models.ts      TypeScript shapes of every JSON response
    │   └── services/analytics.services.ts  one service per backend controller
    ├── shared/
    │   ├── charts.ts                       colours + barChart() / lineChart() builders
    │   ├── format.ts                       $, %, thousands formatting
    │   └── components/
    │       ├── chart.component.ts          <app-chart>      Chart.js wrapper
    │       ├── panel.component.ts          <app-panel>      card with loading / error / empty states
    │       ├── kpi-card.component.ts       <app-kpi-card>   one KPI tile
    │       └── pagination.component.ts     <app-pagination> page buttons + rows per page
    └── pages/
        ├── dashboard/            Overview
        ├── orders/               Orders Management
        ├── products/             Product Analytics
        ├── customers/            Customer Analytics
        ├── regional-analytics/   Regional Analytics
        └── sales-analytics/      Sales Analytics
```

| File | Purpose |
|---|---|
| `app.config.ts` | Registers the router and **`provideHttpClient()`**. Without it, no service could call the API. |
| `app.routes.ts` | `/dashboard`, `/orders`, `/products`, `/customers`, `/regions`, `/sales`. `loadComponent` downloads a page's code only when it is opened. |
| `core/api.config.ts` | `API_BASE_URL = 'http://localhost:8080/api'` (change it here if the port changes). `toHttpParams()` turns an object into `?a=1&b=2` and skips empty filters. |
| `core/models/analytics.models.ts` | Interfaces that mirror the Java DTOs field by field (`KpiSummary`, `OrderRow`, `PageResponse<T>` …). |
| `core/services/analytics.services.ts` | `DashboardService`, `OrderService`, `ProductService`, `CustomerService`, `RegionalService`, `SalesService`, `FilterService`. Each method = one `GET` endpoint and returns an `Observable`. `FilterService` caches the dropdown values with `shareReplay`. |
| `core/loadable.ts` | `loadable(obs)` turns a request into a signal `{loading, error, data}`. `loadableOnChange(querySignal, fn)` re-sends the request whenever the query changes, waits 250–300 ms (debounce, so typing doesn't spam the server) and uses `switchMap` to cancel an outdated request. `errorMessage()` converts HTTP errors into readable text. |
| `shared/charts.ts` | Builds Chart.js configs so every chart looks the same: thin bars with rounded ends, 2px lines, light grid, `$` / `%` axis labels, tooltips with exact values, long names shortened on the axis. |
| `shared/components/chart.component.ts` | `<app-chart [config] [height]>` creates the Chart.js chart, redraws when `config` changes and destroys it when the page closes (no memory leaks). |
| `shared/components/panel.component.ts` | `<app-panel>` card that shows a spinner while loading, a red alert on error, an "inbox" message when empty, otherwise its content. |
| `shared/components/kpi-card.component.ts` | `<app-kpi-card>` icon + label + big value + hint; shows a placeholder bar while loading. |
| `shared/components/pagination.component.ts` | "Showing 11–20 of 9,994", rows-per-page (5/10/20/50/100), first/prev/1-2-3-4-5/next/last. It only *emits* `pageChange` / `sizeChange`; the page sends the new request. |

---

## 3. How Angular talks to Spring Boot

```
user clicks / types
      │
      ▼
component updates a signal  (e.g. query.update(q => ({...q, sortBy:'sales'})))
      │
      ▼
loadableOnChange → debounce → switchMap → service.getOrders(query)
      │
      ▼
HttpClient.get('http://localhost:8080/api/orders', { params })   ← CORS allowed by CorsConfig.java
      │
      ▼
Spring Boot → MySQL → JSON
      │
      ▼
signal becomes {loading:false, data: {...}} → template re-renders table / chart
```

- **Observable**: a request that has not been sent yet. `toSignal()` inside `loadable` subscribes, which actually sends it.
- **Signal**: a value the template reads (`orders().data`). When it changes, Angular updates only the affected parts of the page.
- **computed()**: chart configs are `computed` from the data signals, so a chart redraws automatically when new data arrives.
- **linkedSignal()**: tables keep showing the previous page while the next page loads, so nothing flickers.

---

## 4. Colour rules used by every chart

| Colour | Meaning |
|---|---|
| Blue `#2a78d6` | Sales / revenue |
| Aqua `#1baf7a` | Profit |
| Violet `#6250d6` | Units sold |
| Red `#e34948` | A **negative** value (loss, falling growth, negative margin) |

A measure keeps the same colour on every page. Charts with two series (e.g. sales and profit) show a legend and share **one** value axis (both are dollars). Hover any bar or point for a tooltip with the exact value.

---

## 5. Every page and every chart

Legend for the tables below: **Endpoint** = what Angular calls, **SQL** = the core of what MySQL runs.

### 5.1 Overview (`/dashboard`)

**KPI cards (7):**

| Card | Value | SQL |
|---|---|---|
| Total Revenue | sum of all sales | `SUM(sales)` |
| Total Profit | sum of all profit | `SUM(profit)` |
| Total Orders | distinct orders | `COUNT(DISTINCT order_id)` |
| Total Customers | distinct customers who ordered | `COUNT(DISTINCT customer_id)` |
| Total Products | distinct products sold | `COUNT(DISTINCT product_key)` |
| Quantity Sold | total units | `SUM(quantity)` |
| Avg Order Value | revenue per order | `SUM(sales) / COUNT(DISTINCT order_id)` |

All seven come from **one** call: `GET /api/dashboard/kpis`.

**Charts:**

| Chart | Type | What it shows | How to read it | Endpoint / SQL |
|---|---|---|---|---|
| **Monthly Sales Trend** | Line with light area fill, blue | Total sales for each of the 48 months (2014-01 → 2017-12) | Rising line = growing sales. Look for the yearly pattern: peaks in Sep/Nov/Dec, dip in Jan/Feb. | `/dashboard/monthly-sales` · `GROUP BY DATE_FORMAT(order_date,'%Y-%m')` |
| **Monthly Profit Trend** | Vertical bars, aqua; **red bars = months that lost money** | Total profit for each month | Tall aqua bars are the most profitable months; any red bar is a loss-making month. | same endpoint (the `profit` field) |
| **Category-wise Sales** | Grouped bars: blue = sales, aqua = profit | Furniture, Office Supplies, Technology | Compare the two bars per category: Furniture sells a lot but keeps little profit (thin margin). | `/dashboard/category-sales` · `JOIN products, categories GROUP BY category_name` |
| **Region-wise Sales** | Grouped bars: sales + profit | Central, East, South, West | Shows which region sells the most and whether its profit keeps up. | `/dashboard/region-sales` · `JOIN orders, regions GROUP BY region_name` |
| **Subcategory-wise Sales** | Horizontal bars, blue, sorted high → low | All 17 sub-categories | Longest bar = best-selling sub-category (Phones, Chairs …). Horizontal so long names stay readable. | `/dashboard/subcategory-sales` · `GROUP BY category_name, sub_category ORDER BY sales DESC` |
| **Top 10 Products by Revenue** | Horizontal bars, blue | The 10 products with the highest total sales | Names are shortened on the axis; hover for the full name and exact revenue. | `/dashboard/top-products?limit=10` · `GROUP BY product ORDER BY revenue DESC LIMIT 10` |
| **Top 10 Customers by Revenue** | Horizontal bars, blue | The 10 customers who spent the most | Biggest buyers first. | `/dashboard/top-customers?limit=10` · `GROUP BY customer ORDER BY revenue DESC LIMIT 10` |

### 5.2 Orders Management (`/orders`)

No chart: this page is a server-side data table.

| Control | Effect on the request | SQL it produces |
|---|---|---|
| Order ID box | `orderId=CA-2017` | `o.order_id LIKE '%CA-2017%'` |
| Customer name box | `customerName=Claire` | `c.customer_name LIKE '%Claire%'` |
| Region dropdown | `region=West` | `r.region_name = 'West'` |
| Category dropdown | `category=Technology` | `cat.category_name = 'Technology'` |
| From / To dates | `startDate=…&endDate=…` | `o.order_date >= … AND o.order_date <= …` |
| Sort by dropdown / clicking a column header (Order Date, Customer, Sales, Qty, Discount, Profit) | `sortBy=sales` | `ORDER BY oi.sales` |
| High→Low / Low→High (or clicking the same header again) | `direction=desc` / `asc` | `DESC` / `ASC` |
| Pagination buttons | `page=3` | `OFFSET 30` (size 10) |
| Rows per page | `size=50` | `LIMIT 50` |
| ✕ button | resets everything | – |

- Columns: Order ID, Order Date, Ship Date, Customer, Segment, Region, Product, Category, Sales, Qty, Discount, Profit (negative profit in red, positive in green).
- Every filter change goes back to page 1. Typing is debounced (300 ms).
- The dark box under the table shows **the exact GET URL** sent for the current state.
- States: spinner on first load, an "Updating…" badge while a new page loads (old rows stay visible, dimmed), "No orders match these filters" when empty, a red alert on error.

### 5.3 Product Analytics (`/products`)

**KPI cards:** Total Products (ID + name pairs) · Unique Product IDs · Units Sold · Loss-making Products (`HAVING SUM(profit) < 0`). Endpoint: `/products/summary`.

| Chart | Type | What it shows | How to read it | Endpoint / SQL |
|---|---|---|---|---|
| **Best-selling Products** | Horizontal bars, violet | Top 10 products by **units sold** | Popularity, regardless of price. | `/products/best-selling` · `ORDER BY SUM(quantity) DESC LIMIT 10` |
| **Highest Revenue Products** | Horizontal bars, blue | Top 10 by total sales | The money makers (often expensive items such as copiers). | `/products/top-revenue` · `ORDER BY SUM(sales) DESC` |
| **Highest Profit Products** | Horizontal bars, aqua | Top 10 by total profit | Products that actually earn the most. | `/products/top-profit` · `ORDER BY SUM(profit) DESC` |
| **Lowest Profit Products** | Horizontal bars, **red** (all negative) | The 10 biggest loss makers | Bars grow to the left of zero; longer = bigger loss. Often heavily discounted items. | `/products/lowest-profit` · `ORDER BY SUM(profit) ASC` |
| **Category Performance** | Grouped bars (sales vs profit) **+ table** | Sales, profit, margin %, units per category | Margin column explains the chart: high sales and a low margin means discounts are eating profit. | `/products/category-performance` · `GROUP BY category` + `SUM(profit)/SUM(sales)*100` |
| **Subcategory Performance** | Horizontal bars of **profit**, sorted high → low, red for losses **+ scrollable table** | Profit for each of the 17 sub-categories, plus sales and margin | Red bars (e.g. Tables, Bookcases) are sub-categories that lose money overall. | `/products/subcategory-performance` · `GROUP BY category, sub_category` |

**All Products table:** search (name or ID), category filter, sub-category filter (lists only the sub-categories of the chosen category), sortable Product / Revenue / Profit / Units / Orders headers, server-side pagination. Endpoint: `/products?search=&category=&subCategory=&sortBy=&direction=&page=&size=`.

### 5.4 Customer Analytics (`/customers`)

**KPI cards:** Total Customers · Avg Revenue per Customer · Avg Orders per Customer · Loss-making Customers. Endpoint: `/customers/summary`. SQL: averages over a per-customer sub-query.

| Chart | Type | What it shows | How to read it | Endpoint / SQL |
|---|---|---|---|---|
| **Top 10 Customers** | Horizontal grouped bars: blue = revenue, aqua = profit (red if negative) | The 10 biggest spenders and the profit each one generated | A big blue bar with a small or red profit bar means a large customer who buys at heavy discounts. | `/customers/top?limit=10` · `GROUP BY customer ORDER BY revenue DESC LIMIT 10` |
| **Segment-wise Sales** | Grouped bars (sales vs profit) **+ table** | Consumer, Corporate, Home Office | The table adds each segment's **share of total sales** and number of customers. | `/customers/segment-sales` · `GROUP BY segment` |

**Customer-wise Revenue & Profit table:** every customer with revenue, profit, orders and units. Search by name or ID, filter by segment, click headers to sort (e.g. Profit ascending = least profitable customers first), server-side pagination. Endpoint: `/customers?search=&segment=&sortBy=&direction=&page=&size=`.

### 5.5 Regional Analytics (`/regions`)

| Chart / widget | Type | What it shows | How to read it | Endpoint / SQL |
|---|---|---|---|---|
| **Region-wise Revenue** | Vertical bars, blue | Total sales per region | Which region sells the most. | `/regions/performance` · `GROUP BY region` |
| **Region-wise Profit** | Vertical bars, aqua (red if negative) | Total profit per region | Compare with the revenue chart: a region can sell a lot but earn less. | same endpoint |
| **Top Performing Regions** | Ranking table | Rank, revenue, profit, profit margin, orders, customers | #1 gets a trophy badge. The rank comes from SQL `RANK() OVER (ORDER BY SUM(sales) DESC)`. | same endpoint |
| **State-wise Revenue** | Horizontal bars, blue; *Top 10 / 15 / 25* selector | Best states by sales, optionally inside one region | Pick a region above to see only its states. Chart height grows with the number of bars. | `/regions/states?region=&limit=` · `WHERE (:region IS NULL OR region_name=:region) GROUP BY state ORDER BY sales DESC LIMIT :limit` |
| **City-wise Revenue** | Horizontal bars, blue, labelled "City, State"; *Top N* selector | Best cities by sales, optionally filtered by region **and** state | Choose a state in the second dropdown to drill into its cities. | `/regions/cities?region=&state=&limit=` · `GROUP BY city, state` |

Changing the region resets the state, and each chart only reloads when its own inputs change.

### 5.6 Sales Analytics (`/sales`)

**Date range bar:** *From / To* date pickers plus quick ranges (*Last 30 days*, *Last 90 days*, *Last 365 days*, *Year 2017*). The ranges are counted back from the **last order date in the data** (2017-12-30), because the dataset ends in 2017. Default: last 90 days.

**KPI cards for the chosen range** (*Sales between two dates*): Sales, Profit (+ margin), Orders (+ units), Avg Order Value. Endpoint: `/sales/summary?startDate=&endDate=` · `WHERE order_date BETWEEN :start AND :end`.

| Chart | Type | What it shows | How to read it | Endpoint / SQL |
|---|---|---|---|---|
| **Daily Sales** | Line with area fill, blue | Sales for every day in the chosen range | Spiky by nature (big single orders). Days with no orders are simply absent. | `/sales/daily?startDate=&endDate=` · `GROUP BY DATE_FORMAT(order_date,'%Y-%m-%d')` |
| **Monthly Sales** | Line with area fill, blue | Sales per month, all 48 months | Long-term trend and seasonality. | `/sales/monthly` · `GROUP BY month` |
| **Sales Growth (Month over Month)** | Vertical bars in %; blue = growth, **red = decline** | % change of each month vs the previous month | +80% after a weak month is normal seasonality; look for repeated red bars. First month omitted (it has no previous month). | same endpoint · `LAG(sales) OVER (ORDER BY period)` |
| **Quarterly Sales** | Vertical bars, blue | Sales per quarter (2014-Q1 … 2017-Q4) | Q4 is the strongest quarter every year. | `/sales/quarterly` · `GROUP BY CONCAT(YEAR(d),'-Q',QUARTER(d))` |
| **Yearly Sales** | Grouped bars (sales vs profit) **+ table** | 4 years of sales and profit; the table adds **YoY growth %**, margin, orders | Growth is green when positive, red when negative; the first year shows "–". | `/sales/yearly` · `GROUP BY YEAR(order_date)` + `LAG()` |
| **Profit Trend** | Line, aqua | Profit per month | Dips below zero are loss-making months. The axis is not forced to start at 0, so negative months are visible. | `/sales/monthly` (profit field) |
| **Profit Margin by Quarter** | Vertical bars in %, aqua (red if negative) | profit ÷ sales × 100 for each quarter | Shows whether the business keeps more of each dollar over time. Kept as a separate chart instead of a second axis, because % and $ use different scales. | `/sales/quarterly` · `ROUND(profit/sales*100,2)` |

---

## 6. States every widget handles

| State | What the user sees |
|---|---|
| Loading | spinner "Loading from MySQL…" (KPI cards show a grey placeholder bar) |
| Error | red alert with the backend's message, e.g. *"sortBy must be one of …(HTTP 400)"* or *"Cannot reach the backend…"* |
| Empty | inbox icon + "No data matches the current filters." |
| Data | the chart or table |

---

## 7. Testing the frontend by hand

1. With the backend **stopped**, open the app: every panel shows the "Cannot reach the backend" message. Start the backend and refresh: the data appears.
2. Orders: type `Claire` in Customer name → only Claire's lines; the request box shows `customerName=Claire`.
3. Orders: click the **Sales** header twice → the arrow flips and the URL changes `direction=desc` → `asc`.
4. Orders: choose 50 rows per page, go to the last page → the "Showing x–y of z" numbers match.
5. Regions: choose *West* → state and city charts show only western states; choose *California* → the city chart shows only Californian cities.
6. Sales: click *Last 30 days* → KPI cards and the daily chart change; pick a From date after the To date → the date picker prevents it (and the API would return 400).
7. Open DevTools (F12) → **Network** tab → watch each `GET` request and its JSON response.
