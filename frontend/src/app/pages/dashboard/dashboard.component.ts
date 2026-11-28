import { Component, computed, inject } from '@angular/core';
import { DashboardService } from '../../core/services/analytics.services';
import { loadable } from '../../core/loadable';
import { COLORS, barChart, lineChart } from '../../shared/charts';
import { ChartComponent } from '../../shared/components/chart.component';
import { KpiCardComponent } from '../../shared/components/kpi-card.component';
import { PanelComponent } from '../../shared/components/panel.component';
import { formatInteger, formatMoney, formatMoney2 } from '../../shared/format';

/**
 * Overview dashboard: 7 KPI cards + 7 charts.
 * Each `loadable(...)` call below fires ONE GET request when the page opens.
 */
@Component({
  selector: 'app-dashboard',
  imports: [ChartComponent, KpiCardComponent, PanelComponent],
  templateUrl: './dashboard.component.html',
})
export class DashboardComponent {
  private api = inject(DashboardService);

  // ---- data (each one = one API call) ----
  kpis = loadable(this.api.getKpis());               // GET /api/dashboard/kpis
  monthly = loadable(this.api.getMonthlySales());    // GET /api/dashboard/monthly-sales
  categories = loadable(this.api.getCategorySales()); // GET /api/dashboard/category-sales
  subCategories = loadable(this.api.getSubCategorySales()); // GET /api/dashboard/subcategory-sales
  regions = loadable(this.api.getRegionSales());     // GET /api/dashboard/region-sales
  topProducts = loadable(this.api.getTopProducts(10));   // GET /api/dashboard/top-products?limit=10
  topCustomers = loadable(this.api.getTopCustomers(10)); // GET /api/dashboard/top-customers?limit=10

  // ---- KPI card values ----
  kpiCards = computed(() => {
    const k = this.kpis().data;
    return [
      { label: 'Total Revenue', value: k && formatMoney(k.totalRevenue), icon: 'bi-cash-stack', hint: 'SUM(sales)' },
      { label: 'Total Profit', value: k && formatMoney(k.totalProfit), icon: 'bi-piggy-bank', hint: 'SUM(profit)' },
      { label: 'Total Orders', value: k && formatInteger(k.totalOrders), icon: 'bi-receipt', hint: 'COUNT(DISTINCT order_id)' },
      { label: 'Total Customers', value: k && formatInteger(k.totalCustomers), icon: 'bi-people', hint: 'COUNT(DISTINCT customer_id)' },
      { label: 'Total Products', value: k && formatInteger(k.totalProducts), icon: 'bi-box-seam', hint: 'Products with sales' },
      { label: 'Quantity Sold', value: k && formatInteger(k.totalQuantity), icon: 'bi-cart-check', hint: 'SUM(quantity)' },
      { label: 'Avg Order Value', value: k && formatMoney2(k.averageOrderValue), icon: 'bi-calculator', hint: 'Revenue ÷ orders' },
    ];
  });

  // ---- chart configurations (rebuilt automatically when data arrives) ----
  monthlySalesChart = computed(() => {
    const d = this.monthly().data ?? [];
    return lineChart(d.map((m) => m.month), [{ label: 'Sales', data: d.map((m) => m.sales), color: COLORS.sales }], { fill: true });
  });

  monthlyProfitChart = computed(() => {
    const d = this.monthly().data ?? [];
    return barChart(d.map((m) => m.month), [
      { label: 'Profit', data: d.map((m) => m.profit), color: COLORS.profit, signColors: true },
    ]);
  });

  categoryChart = computed(() => {
    const d = this.categories().data ?? [];
    return barChart(d.map((c) => c.category), [
      { label: 'Sales', data: d.map((c) => c.sales), color: COLORS.sales },
      { label: 'Profit', data: d.map((c) => c.profit), color: COLORS.profit, signColors: true },
    ]);
  });

  subCategoryChart = computed(() => {
    const d = this.subCategories().data ?? [];
    return barChart(d.map((s) => s.subCategory), [{ label: 'Sales', data: d.map((s) => s.sales), color: COLORS.sales }], {
      horizontal: true,
    });
  });

  regionChart = computed(() => {
    const d = this.regions().data ?? [];
    return barChart(d.map((r) => r.region), [
      { label: 'Sales', data: d.map((r) => r.sales), color: COLORS.sales },
      { label: 'Profit', data: d.map((r) => r.profit), color: COLORS.profit, signColors: true },
    ]);
  });

  topProductsChart = computed(() => {
    const d = this.topProducts().data ?? [];
    return barChart(d.map((p) => p.productName), [{ label: 'Revenue', data: d.map((p) => p.revenue), color: COLORS.sales }], {
      horizontal: true,
    });
  });

  topCustomersChart = computed(() => {
    const d = this.topCustomers().data ?? [];
    return barChart(d.map((c) => c.customerName), [{ label: 'Revenue', data: d.map((c) => c.revenue), color: COLORS.sales }], {
      horizontal: true,
    });
  });
}
