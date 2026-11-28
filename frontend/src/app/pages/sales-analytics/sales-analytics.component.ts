import { Component, computed, inject, linkedSignal } from '@angular/core';
import { NEVER } from 'rxjs';
import { FilterService, SalesService } from '../../core/services/analytics.services';
import { loadable, loadableOnChange } from '../../core/loadable';
import { COLORS, barChart, lineChart } from '../../shared/charts';
import { ChartComponent } from '../../shared/components/chart.component';
import { KpiCardComponent } from '../../shared/components/kpi-card.component';
import { PanelComponent } from '../../shared/components/panel.component';
import { formatInteger, formatMoney, formatMoney2, formatPercent } from '../../shared/format';

interface DateRange {
  start: string; // yyyy-MM-dd
  end: string;
}

/** Adds (or subtracts) days to a 'yyyy-MM-dd' string without timezone surprises. */
function addDays(iso: string, days: number): string {
  const d = new Date(iso + 'T00:00:00Z');
  d.setUTCDate(d.getUTCDate() + days);
  return d.toISOString().slice(0, 10);
}

/** Sales Analytics: date-range summary, daily / monthly / quarterly / yearly sales, growth, profit trends. */
@Component({
  selector: 'app-sales-analytics',
  imports: [ChartComponent, KpiCardComponent, PanelComponent],
  templateUrl: './sales-analytics.component.html',
})
export class SalesAnalyticsComponent {
  private api = inject(SalesService);
  private filterService = inject(FilterService);

  filters = loadable(this.filterService.options$);   // GET /api/filters (gives the last order date)
  monthly = loadable(this.api.getMonthly());         // GET /api/sales/monthly
  quarterly = loadable(this.api.getQuarterly());     // GET /api/sales/quarterly
  yearly = loadable(this.api.getYearly());           // GET /api/sales/yearly

  /** Starts as "last 90 days of data" once we know the last order date; the user can change it. */
  range = linkedSignal<DateRange | null>(() => {
    const max = this.filters().data?.maxOrderDate;
    return max ? { start: addDays(max, -89), end: max } : null;
  });

  daily = loadableOnChange(this.range, (r) => (r ? this.api.getDaily(r.start, r.end) : NEVER));     // GET /api/sales/daily
  summary = loadableOnChange(this.range, (r) => (r ? this.api.getSummary(r.start, r.end) : NEVER)); // GET /api/sales/summary

  /** Quick range buttons, all relative to the LAST date in the dataset. */
  presets = computed(() => {
    const max = this.filters().data?.maxOrderDate;
    if (!max) return [];
    const year = max.slice(0, 4);
    return [
      { label: 'Last 30 days', range: { start: addDays(max, -29), end: max } },
      { label: 'Last 90 days', range: { start: addDays(max, -89), end: max } },
      { label: 'Last 365 days', range: { start: addDays(max, -364), end: max } },
      { label: `Year ${year}`, range: { start: `${year}-01-01`, end: max } },
    ];
  });

  summaryCards = computed(() => {
    const s = this.summary().data;
    return [
      { label: 'Sales in range', value: s && formatMoney(s.sales), icon: 'bi-cash-stack', hint: 'WHERE order_date BETWEEN …' },
      { label: 'Profit in range', value: s && formatMoney(s.profit), icon: 'bi-piggy-bank', hint: s ? `${formatPercent(s.sales ? (s.profit / s.sales) * 100 : 0)} margin` : '' },
      { label: 'Orders in range', value: s && formatInteger(s.orders), icon: 'bi-receipt', hint: s ? `${formatInteger(s.quantity)} units` : '' },
      { label: 'Avg order value', value: s && formatMoney2(s.averageOrderValue), icon: 'bi-calculator', hint: 'Sales ÷ orders' },
    ];
  });

  // ---------- charts ----------
  dailyChart = computed(() => {
    const d = this.daily().data ?? [];
    return lineChart(d.map((p) => p.period), [{ label: 'Sales', data: d.map((p) => p.sales), color: COLORS.sales }], { fill: true });
  });

  monthlyChart = computed(() => {
    const d = this.monthly().data ?? [];
    return lineChart(d.map((p) => p.period), [{ label: 'Sales', data: d.map((p) => p.sales), color: COLORS.sales }], { fill: true });
  });

  /** Month-over-month growth %. The first month has no previous month, so it is skipped. */
  growthChart = computed(() => {
    const d = (this.monthly().data ?? []).filter((p) => p.growthPercent !== null);
    return barChart(
      d.map((p) => p.period),
      [{ label: 'Growth vs previous month', data: d.map((p) => p.growthPercent as number), color: COLORS.sales, signColors: true }],
      { format: 'percent' },
    );
  });

  quarterlyChart = computed(() => {
    const d = this.quarterly().data ?? [];
    return barChart(d.map((p) => p.period), [{ label: 'Sales', data: d.map((p) => p.sales), color: COLORS.sales }]);
  });

  yearlyChart = computed(() => {
    const d = this.yearly().data ?? [];
    return barChart(d.map((p) => p.period), [
      { label: 'Sales', data: d.map((p) => p.sales), color: COLORS.sales },
      { label: 'Profit', data: d.map((p) => p.profit), color: COLORS.profit, signColors: true },
    ]);
  });

  profitTrendChart = computed(() => {
    const d = this.monthly().data ?? [];
    return lineChart(d.map((p) => p.period), [{ label: 'Profit', data: d.map((p) => p.profit), color: COLORS.profit }]);
  });

  marginChart = computed(() => {
    const d = this.quarterly().data ?? [];
    return barChart(
      d.map((p) => p.period),
      [{ label: 'Profit margin', data: d.map((p) => p.profitMargin), color: COLORS.profit, signColors: true }],
      { format: 'percent' },
    );
  });

  // ---------- actions ----------
  setStart(start: string): void {
    const r = this.range();
    if (r && start) this.range.set({ ...r, start });
  }
  setEnd(end: string): void {
    const r = this.range();
    if (r && end) this.range.set({ ...r, end });
  }
  applyPreset(range: DateRange): void {
    this.range.set(range);
  }
  isActive(range: DateRange): boolean {
    const r = this.range();
    return !!r && r.start === range.start && r.end === range.end;
  }

  money = formatMoney;
  int = formatInteger;
  pct = (v: number | null) => formatPercent(v, true);
  plainPct = (v: number) => formatPercent(v);
}
