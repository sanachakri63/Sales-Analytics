/**
 * TypeScript shapes of the JSON returned by Spring Boot.
 * Each interface mirrors one Java DTO (same field names, camelCase).
 * BigDecimal arrives as a JSON number, LocalDate as a 'yyyy-MM-dd' string.
 */

// ---------- Overview dashboard ----------
export interface KpiSummary {
  totalRevenue: number;
  totalProfit: number;
  totalOrders: number;
  totalCustomers: number;
  totalProducts: number;
  totalQuantity: number;
  averageOrderValue: number;
}

export interface MonthlyTrend {
  month: string; // '2017-03'
  sales: number;
  profit: number;
  orders: number;
}

export interface CategorySales {
  category: string;
  sales: number;
  profit: number;
  quantity: number;
  orders: number;
  profitMargin: number;
}

export interface SubCategorySales {
  category: string;
  subCategory: string;
  sales: number;
  profit: number;
  quantity: number;
  profitMargin: number;
}

export interface RegionSales {
  region: string;
  sales: number;
  profit: number;
  orders: number;
  customers: number;
  profitMargin: number;
  salesRank: number;
}

export interface TopProduct {
  productId: string;
  productName: string;
  category: string;
  subCategory: string;
  revenue: number;
  profit: number;
  unitsSold: number;
  orders: number;
}

export interface TopCustomer {
  customerId: string;
  customerName: string;
  segment: string;
  revenue: number;
  profit: number;
  orders: number;
}

// ---------- Paginated lists ----------
export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  first: boolean;
  last: boolean;
}

export interface OrderRow {
  rowId: number;
  orderId: string;
  orderDate: string;
  shipDate: string;
  customerName: string;
  segment: string;
  region: string;
  productName: string;
  category: string;
  sales: number;
  quantity: number;
  discount: number;
  profit: number;
}

export type ProductRow = TopProduct;

export interface CustomerRow {
  customerId: string;
  customerName: string;
  segment: string;
  revenue: number;
  profit: number;
  orders: number;
  unitsSold: number;
}

export type SortDirection = 'asc' | 'desc';

export interface OrderQuery {
  orderId?: string;
  customerName?: string;
  region?: string;
  category?: string;
  startDate?: string;
  endDate?: string;
  sortBy: string;
  direction: SortDirection;
  page: number;
  size: number;
}

export interface ProductQuery {
  search?: string;
  category?: string;
  subCategory?: string;
  sortBy: string;
  direction: SortDirection;
  page: number;
  size: number;
}

export interface CustomerQuery {
  search?: string;
  segment?: string;
  sortBy: string;
  direction: SortDirection;
  page: number;
  size: number;
}

// ---------- Filters ----------
export interface CategoryOption {
  category: string;
  subCategory: string;
}

export interface FilterOptions {
  regions: string[];
  categories: string[];
  subCategories: CategoryOption[];
  segments: string[];
  minOrderDate: string;
  maxOrderDate: string;
}

// ---------- Product / customer pages ----------
export interface ProductSummary {
  totalProducts: number;
  uniqueProductIds: number;
  totalUnitsSold: number;
  lossMakingProducts: number;
}

export interface CustomerSummary {
  totalCustomers: number;
  averageRevenuePerCustomer: number;
  averageOrdersPerCustomer: number;
  lossMakingCustomers: number;
}

export interface SegmentSales {
  segment: string;
  sales: number;
  profit: number;
  customers: number;
  orders: number;
}

// ---------- Regional page ----------
export interface StateSales {
  state: string;
  region: string;
  sales: number;
  profit: number;
  orders: number;
}

export interface CitySales {
  city: string;
  state: string;
  sales: number;
  profit: number;
  orders: number;
}

// ---------- Sales page ----------
export interface PeriodSales {
  period: string; // '2017-03-15' | '2017-03' | '2017-Q1' | '2017'
  sales: number;
  profit: number;
  orders: number;
  profitMargin: number;
  growthPercent: number | null; // null for the first period
}

export interface DateRangeSummary {
  sales: number;
  profit: number;
  orders: number;
  quantity: number;
  averageOrderValue: number;
}

// ---------- Errors ----------
export interface ApiError {
  status: number;
  error: string;
  message: string;
  path: string;
}
