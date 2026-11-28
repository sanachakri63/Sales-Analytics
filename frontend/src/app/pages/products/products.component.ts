import { Component, computed, inject, linkedSignal, signal } from '@angular/core';
import { PageResponse, ProductQuery, ProductRow, TopProduct } from '../../core/models/analytics.models';
import { FilterService, ProductService } from '../../core/services/analytics.services';
import { Loadable, loadable, loadableOnChange } from '../../core/loadable';
import { COLORS, barChart } from '../../shared/charts';
import { ChartComponent } from '../../shared/components/chart.component';
import { KpiCardComponent } from '../../shared/components/kpi-card.component';
import { PaginationComponent } from '../../shared/components/pagination.component';
import { PanelComponent } from '../../shared/components/panel.component';
import { formatInteger, formatMoney, formatMoney2, formatPercent } from '../../shared/format';

const DEFAULT_QUERY: ProductQuery = {
  search: '',
  category: '',
  subCategory: '',
  sortBy: 'revenue',
  direction: 'desc',
  page: 0,
  size: 10,
};

/** Product Analytics: KPIs, four top-10 rankings, category tables, full product list. */
@Component({
  selector: 'app-products',
  imports: [ChartComponent, KpiCardComponent, PaginationComponent, PanelComponent],
  templateUrl: './products.component.html',
})
export class ProductsComponent {
  private api = inject(ProductService);
  private filterService = inject(FilterService);

  summary = loadable(this.api.getSummary());                 // GET /api/products/summary
  bestSelling = loadable(this.api.getBestSelling(10));       // GET /api/products/best-selling
  topRevenue = loadable(this.api.getTopRevenue(10));         // GET /api/products/top-revenue
  topProfit = loadable(this.api.getTopProfit(10));           // GET /api/products/top-profit
  lowestProfit = loadable(this.api.getLowestProfit(10));     // GET /api/products/lowest-profit
  categories = loadable(this.api.getCategoryPerformance());  // GET /api/products/category-performance
  subCategories = loadable(this.api.getSubCategoryPerformance()); // GET /api/products/subcategory-performance
  filters = loadable(this.filterService.options$);           // GET /api/filters

  // ---------- product table ----------
  query = signal<ProductQuery>({ ...DEFAULT_QUERY });
  products = loadableOnChange(this.query, (q) => this.api.getProducts(q), 300); // GET /api/products?...
  page = linkedSignal<Loadable<PageResponse<ProductRow>>, PageResponse<ProductRow> | null>({
    source: this.products,
    computation: (state, previous) => state.data ?? previous?.value ?? null,
  });

  /** Sub-category dropdown only lists the ones inside the chosen category. */
  subCategoryOptions = computed(() => {
    const all = this.filters().data?.subCategories ?? [];
    const cat = this.query().category;
    return all.filter((s) => !cat || s.category === cat).map((s) => s.subCategory);
  });

  readonly sortOptions = [
    { key: 'revenue', label: 'Revenue' },
    { key: 'profit', label: 'Profit' },
    { key: 'unitsSold', label: 'Units sold' },
    { key: 'orders', label: 'Orders' },
    { key: 'productName', label: 'Product name' },
  ];

  kpiCards = computed(() => {
    const s = this.summary().data;
    return [
      { label: 'Total Products', value: s && formatInteger(s.totalProducts), icon: 'bi-box-seam', hint: 'Product ID + name pairs' },
      { label: 'Unique Product IDs', value: s && formatInteger(s.uniqueProductIds), icon: 'bi-upc-scan', hint: 'COUNT(DISTINCT product_id)' },
      { label: 'Units Sold', value: s && formatInteger(s.totalUnitsSold), icon: 'bi-cart-check', hint: 'SUM(quantity)' },
      { label: 'Loss-making Products', value: s && formatInteger(s.lossMakingProducts), icon: 'bi-graph-down-arrow', hint: 'HAVING SUM(profit) < 0' },
    ];
  });

  // ---------- charts ----------
  private ranking(data: TopProduct[] | null, field: 'revenue' | 'profit' | 'unitsSold', label: string, color: string) {
    const d = data ?? [];
    return barChart(
      d.map((p) => p.productName),
      [{ label, data: d.map((p) => p[field]), color, signColors: field === 'profit' }],
      { horizontal: true, format: field === 'unitsSold' ? 'integer' : 'money' },
    );
  }

  bestSellingChart = computed(() => this.ranking(this.bestSelling().data, 'unitsSold', 'Units sold', COLORS.units));
  topRevenueChart = computed(() => this.ranking(this.topRevenue().data, 'revenue', 'Revenue', COLORS.sales));
  topProfitChart = computed(() => this.ranking(this.topProfit().data, 'profit', 'Profit', COLORS.profit));
  lowestProfitChart = computed(() => this.ranking(this.lowestProfit().data, 'profit', 'Profit', COLORS.profit));

  categoryChart = computed(() => {
    const d = this.categories().data ?? [];
    return barChart(d.map((c) => c.category), [
      { label: 'Sales', data: d.map((c) => c.sales), color: COLORS.sales },
      { label: 'Profit', data: d.map((c) => c.profit), color: COLORS.profit, signColors: true },
    ]);
  });

  subCategoryProfitChart = computed(() => {
    const d = [...(this.subCategories().data ?? [])].sort((a, b) => b.profit - a.profit);
    return barChart(
      d.map((s) => s.subCategory),
      [{ label: 'Profit', data: d.map((s) => s.profit), color: COLORS.profit, signColors: true }],
      { horizontal: true },
    );
  });

  // ---------- actions ----------
  setFilter(key: keyof ProductQuery, value: string): void {
    this.query.update((q) => ({
      ...q,
      [key]: value,
      // changing the category clears a sub-category that no longer fits
      ...(key === 'category' ? { subCategory: '' } : {}),
      page: 0,
    }));
  }

  setSort(sortBy: string): void {
    this.query.update((q) => ({
      ...q,
      sortBy,
      direction: q.sortBy === sortBy && q.direction === 'desc' ? 'asc' : 'desc',
      page: 0,
    }));
  }

  setPage(page: number): void {
    this.query.update((q) => ({ ...q, page }));
  }

  setSize(size: number): void {
    this.query.update((q) => ({ ...q, size, page: 0 }));
  }

  sortIcon(column: string): string {
    const q = this.query();
    if (q.sortBy !== column) return 'bi-arrow-down-up opacity-50';
    return q.direction === 'asc' ? 'bi-sort-up' : 'bi-sort-down';
  }

  money = formatMoney;
  money2 = formatMoney2;
  int = formatInteger;
  pct = (v: number) => formatPercent(v);
}
