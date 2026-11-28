import { Component, computed, inject, linkedSignal, signal } from '@angular/core';
import { OrderQuery, OrderRow, PageResponse, SortDirection } from '../../core/models/analytics.models';
import { FilterService, OrderService } from '../../core/services/analytics.services';
import { Loadable, loadable, loadableOnChange } from '../../core/loadable';
import { PaginationComponent } from '../../shared/components/pagination.component';
import { PanelComponent } from '../../shared/components/panel.component';
import { formatInteger, formatMoney2, formatPercent } from '../../shared/format';

const DEFAULT_QUERY: OrderQuery = {
  orderId: '',
  customerName: '',
  region: '',
  category: '',
  startDate: '',
  endDate: '',
  sortBy: 'orderDate',
  direction: 'desc',
  page: 0,
  size: 10,
};

/**
 * Orders Management.
 *
 * FLOW when the user picks "Sales: Highest to Lowest":
 *  1. setSort('sales', 'desc') updates the `query` signal.
 *  2. loadableOnChange sees the new query and calls OrderService.getOrders(query).
 *  3. HttpClient sends GET /api/orders?sortBy=sales&direction=desc&page=0&size=10
 *  4. Spring Boot validates "sales", builds ORDER BY oi.sales DESC, MySQL runs it.
 *  5. JSON comes back -> `orders` signal updates -> the table re-renders.
 */
@Component({
  selector: 'app-orders',
  imports: [PaginationComponent, PanelComponent],
  templateUrl: './orders.component.html',
})
export class OrdersComponent {
  private orderService = inject(OrderService);
  private filterService = inject(FilterService);

  readonly sortOptions = [
    { key: 'orderDate', label: 'Order Date' },
    { key: 'sales', label: 'Sales' },
    { key: 'profit', label: 'Profit' },
    { key: 'quantity', label: 'Quantity' },
    { key: 'discount', label: 'Discount' },
    { key: 'customerName', label: 'Customer Name' },
  ];

  /** Every filter, the sort and the page live in ONE signal. */
  query = signal<OrderQuery>({ ...DEFAULT_QUERY });

  filters = loadable(this.filterService.options$);
  orders = loadableOnChange(this.query, (q) => this.orderService.getOrders(q), 300);

  requestUrl = computed(() => this.orderService.describeRequest(this.query()));

  /** Keep showing the previous page while the next one loads (no flicker). */
  page = linkedSignal<Loadable<PageResponse<OrderRow>>, PageResponse<OrderRow> | null>({
    source: this.orders,
    computation: (state, previous) => state.data ?? previous?.value ?? null,
  });

  // ---------- user actions ----------

  /** Any filter change goes back to page 0. */
  setFilter(key: keyof OrderQuery, value: string): void {
    this.query.update((q) => ({ ...q, [key]: value, page: 0 }));
  }

  setSort(sortBy: string, direction?: SortDirection): void {
    this.query.update((q) => {
      // clicking the active column header flips the direction
      const dir = direction ?? (q.sortBy === sortBy ? (q.direction === 'asc' ? 'desc' : 'asc') : 'desc');
      return { ...q, sortBy, direction: dir, page: 0 };
    });
  }

  setDirection(direction: SortDirection): void {
    this.query.update((q) => ({ ...q, direction, page: 0 }));
  }

  setPage(page: number): void {
    this.query.update((q) => ({ ...q, page }));
  }

  setSize(size: number): void {
    this.query.update((q) => ({ ...q, size, page: 0 }));
  }

  reset(): void {
    this.query.set({ ...DEFAULT_QUERY });
  }

  sortIcon(column: string): string {
    const q = this.query();
    if (q.sortBy !== column) return 'bi-arrow-down-up opacity-50';
    return q.direction === 'asc' ? 'bi-sort-up' : 'bi-sort-down';
  }

  // template helpers
  money = formatMoney2;
  int = formatInteger;
  pct = (v: number) => formatPercent(v * 100);
}
