import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, shareReplay } from 'rxjs';
import { API_BASE_URL, toHttpParams } from '../api.config';
import {
  CategorySales,
  CitySales,
  CustomerQuery,
  CustomerRow,
  CustomerSummary,
  DateRangeSummary,
  FilterOptions,
  KpiSummary,
  MonthlyTrend,
  OrderQuery,
  OrderRow,
  PageResponse,
  PeriodSales,
  ProductQuery,
  ProductRow,
  ProductSummary,
  RegionSales,
  SegmentSales,
  StateSales,
  SubCategorySales,
  TopCustomer,
  TopProduct,
} from '../models/analytics.models';

/*
 * One service per backend controller. Each method = one GET endpoint.
 * HttpClient returns an Observable: nothing is sent until someone subscribes
 * (our loadable() helper subscribes for us).
 */

@Injectable({ providedIn: 'root' })
export class DashboardService {
  private http = inject(HttpClient);
  private url = `${API_BASE_URL}/dashboard`;

  getKpis(): Observable<KpiSummary> {
    return this.http.get<KpiSummary>(`${this.url}/kpis`);
  }
  getMonthlySales(): Observable<MonthlyTrend[]> {
    return this.http.get<MonthlyTrend[]>(`${this.url}/monthly-sales`);
  }
  getCategorySales(): Observable<CategorySales[]> {
    return this.http.get<CategorySales[]>(`${this.url}/category-sales`);
  }
  getSubCategorySales(): Observable<SubCategorySales[]> {
    return this.http.get<SubCategorySales[]>(`${this.url}/subcategory-sales`);
  }
  getRegionSales(): Observable<RegionSales[]> {
    return this.http.get<RegionSales[]>(`${this.url}/region-sales`);
  }
  getTopProducts(limit = 10): Observable<TopProduct[]> {
    return this.http.get<TopProduct[]>(`${this.url}/top-products`, { params: toHttpParams({ limit }) });
  }
  getTopCustomers(limit = 10): Observable<TopCustomer[]> {
    return this.http.get<TopCustomer[]>(`${this.url}/top-customers`, { params: toHttpParams({ limit }) });
  }
}

@Injectable({ providedIn: 'root' })
export class OrderService {
  private http = inject(HttpClient);

  /** GET /api/orders?orderId=..&region=..&sortBy=sales&direction=desc&page=0&size=10 */
  getOrders(query: OrderQuery): Observable<PageResponse<OrderRow>> {
    return this.http.get<PageResponse<OrderRow>>(`${API_BASE_URL}/orders`, {
      params: toHttpParams(query),
    });
  }

  /** The exact URL the request above will call (shown on the page for learning). */
  describeRequest(query: OrderQuery): string {
    const qs = toHttpParams(query).toString();
    return `GET ${API_BASE_URL}/orders${qs ? '?' + qs : ''}`;
  }
}

@Injectable({ providedIn: 'root' })
export class ProductService {
  private http = inject(HttpClient);
  private url = `${API_BASE_URL}/products`;

  getProducts(query: ProductQuery): Observable<PageResponse<ProductRow>> {
    return this.http.get<PageResponse<ProductRow>>(this.url, { params: toHttpParams(query) });
  }
  getSummary(): Observable<ProductSummary> {
    return this.http.get<ProductSummary>(`${this.url}/summary`);
  }
  getBestSelling(limit = 10): Observable<TopProduct[]> {
    return this.http.get<TopProduct[]>(`${this.url}/best-selling`, { params: toHttpParams({ limit }) });
  }
  getTopRevenue(limit = 10): Observable<TopProduct[]> {
    return this.http.get<TopProduct[]>(`${this.url}/top-revenue`, { params: toHttpParams({ limit }) });
  }
  getTopProfit(limit = 10): Observable<TopProduct[]> {
    return this.http.get<TopProduct[]>(`${this.url}/top-profit`, { params: toHttpParams({ limit }) });
  }
  getLowestProfit(limit = 10): Observable<TopProduct[]> {
    return this.http.get<TopProduct[]>(`${this.url}/lowest-profit`, { params: toHttpParams({ limit }) });
  }
  getCategoryPerformance(): Observable<CategorySales[]> {
    return this.http.get<CategorySales[]>(`${this.url}/category-performance`);
  }
  getSubCategoryPerformance(): Observable<SubCategorySales[]> {
    return this.http.get<SubCategorySales[]>(`${this.url}/subcategory-performance`);
  }
}

@Injectable({ providedIn: 'root' })
export class CustomerService {
  private http = inject(HttpClient);
  private url = `${API_BASE_URL}/customers`;

  getCustomers(query: CustomerQuery): Observable<PageResponse<CustomerRow>> {
    return this.http.get<PageResponse<CustomerRow>>(this.url, { params: toHttpParams(query) });
  }
  getSummary(): Observable<CustomerSummary> {
    return this.http.get<CustomerSummary>(`${this.url}/summary`);
  }
  getTopCustomers(limit = 10): Observable<TopCustomer[]> {
    return this.http.get<TopCustomer[]>(`${this.url}/top`, { params: toHttpParams({ limit }) });
  }
  getSegmentSales(): Observable<SegmentSales[]> {
    return this.http.get<SegmentSales[]>(`${this.url}/segment-sales`);
  }
}

@Injectable({ providedIn: 'root' })
export class RegionalService {
  private http = inject(HttpClient);
  private url = `${API_BASE_URL}/regions`;

  getPerformance(): Observable<RegionSales[]> {
    return this.http.get<RegionSales[]>(`${this.url}/performance`);
  }
  getStates(region: string, limit = 15): Observable<StateSales[]> {
    return this.http.get<StateSales[]>(`${this.url}/states`, { params: toHttpParams({ region, limit }) });
  }
  getCities(region: string, state: string, limit = 15): Observable<CitySales[]> {
    return this.http.get<CitySales[]>(`${this.url}/cities`, {
      params: toHttpParams({ region, state, limit }),
    });
  }
}

@Injectable({ providedIn: 'root' })
export class SalesService {
  private http = inject(HttpClient);
  private url = `${API_BASE_URL}/sales`;

  getDaily(startDate: string, endDate: string): Observable<PeriodSales[]> {
    return this.http.get<PeriodSales[]>(`${this.url}/daily`, { params: toHttpParams({ startDate, endDate }) });
  }
  getMonthly(): Observable<PeriodSales[]> {
    return this.http.get<PeriodSales[]>(`${this.url}/monthly`);
  }
  getQuarterly(): Observable<PeriodSales[]> {
    return this.http.get<PeriodSales[]>(`${this.url}/quarterly`);
  }
  getYearly(): Observable<PeriodSales[]> {
    return this.http.get<PeriodSales[]>(`${this.url}/yearly`);
  }
  getSummary(startDate: string, endDate: string): Observable<DateRangeSummary> {
    return this.http.get<DateRangeSummary>(`${this.url}/summary`, {
      params: toHttpParams({ startDate, endDate }),
    });
  }
}

@Injectable({ providedIn: 'root' })
export class FilterService {
  private http = inject(HttpClient);

  /** Dropdown values never change while the app runs, so fetch once and share. */
  readonly options$: Observable<FilterOptions> = this.http
    .get<FilterOptions>(`${API_BASE_URL}/filters`)
    .pipe(shareReplay({ bufferSize: 1, refCount: false }));
}
