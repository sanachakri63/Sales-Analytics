import { Component, computed, inject, linkedSignal, signal } from '@angular/core';
import { CustomerQuery, CustomerRow, PageResponse } from '../../core/models/analytics.models';
import { CustomerService, FilterService } from '../../core/services/analytics.services';
import { Loadable, loadable, loadableOnChange } from '../../core/loadable';
import { COLORS, barChart } from '../../shared/charts';
import { ChartComponent } from '../../shared/components/chart.component';
import { KpiCardComponent } from '../../shared/components/kpi-card.component';
import { PaginationComponent } from '../../shared/components/pagination.component';
import { PanelComponent } from '../../shared/components/panel.component';
import { formatDecimal, formatInteger, formatMoney, formatMoney2, formatPercent } from '../../shared/format';

const DEFAULT_QUERY: CustomerQuery = {
  search: '',
  segment: '',
  sortBy: 'revenue',
  direction: 'desc',
  page: 0,
  size: 10,
};

/** Customer Analytics: KPIs, top 10 customers, segment sales, customer-wise revenue & profit table. */
@Component({
  selector: 'app-customers',
  imports: [ChartComponent, KpiCardComponent, PaginationComponent, PanelComponent],
  templateUrl: './customers.component.html',
})
export class CustomersComponent {
  private api = inject(CustomerService);
  private filterService = inject(FilterService);

  summary = loadable(this.api.getSummary());          // GET /api/customers/summary
  top = loadable(this.api.getTopCustomers(10));       // GET /api/customers/top?limit=10
  segments = loadable(this.api.getSegmentSales());    // GET /api/customers/segment-sales
  filters = loadable(this.filterService.options$);    // GET /api/filters

  query = signal<CustomerQuery>({ ...DEFAULT_QUERY });
  customers = loadableOnChange(this.query, (q) => this.api.getCustomers(q), 300); // GET /api/customers?...
  page = linkedSignal<Loadable<PageResponse<CustomerRow>>, PageResponse<CustomerRow> | null>({
    source: this.customers,
    computation: (state, previous) => state.data ?? previous?.value ?? null,
  });

  kpiCards = computed(() => {
    const s = this.summary().data;
    return [
      { label: 'Total Customers', value: s && formatInteger(s.totalCustomers), icon: 'bi-people', hint: 'Customers who placed an order' },
      { label: 'Avg Revenue / Customer', value: s && formatMoney2(s.averageRevenuePerCustomer), icon: 'bi-person-badge', hint: 'AVG of each customer’s SUM(sales)' },
      { label: 'Avg Orders / Customer', value: s && formatDecimal(s.averageOrdersPerCustomer), icon: 'bi-bag', hint: 'AVG of COUNT(DISTINCT order_id)' },
      { label: 'Loss-making Customers', value: s && formatInteger(s.lossMakingCustomers), icon: 'bi-person-dash', hint: 'Total profit below zero' },
    ];
  });

  topChart = computed(() => {
    const d = this.top().data ?? [];
    return barChart(d.map((c) => c.customerName), [
      { label: 'Revenue', data: d.map((c) => c.revenue), color: COLORS.sales },
      { label: 'Profit', data: d.map((c) => c.profit), color: COLORS.profit, signColors: true },
    ], { horizontal: true });
  });

  segmentChart = computed(() => {
    const d = this.segments().data ?? [];
    return barChart(d.map((s) => s.segment), [
      { label: 'Sales', data: d.map((s) => s.sales), color: COLORS.sales },
      { label: 'Profit', data: d.map((s) => s.profit), color: COLORS.profit, signColors: true },
    ]);
  });

  /** Share of total sales per segment, for the table under the chart. */
  segmentShare = computed(() => {
    const d = this.segments().data ?? [];
    const total = d.reduce((sum, s) => sum + s.sales, 0);
    return d.map((s) => ({ ...s, share: total ? (s.sales / total) * 100 : 0 }));
  });

  setFilter(key: keyof CustomerQuery, value: string): void {
    this.query.update((q) => ({ ...q, [key]: value, page: 0 }));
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
