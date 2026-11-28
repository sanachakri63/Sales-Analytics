import { Component, computed, inject, signal } from '@angular/core';
import { FilterService, RegionalService } from '../../core/services/analytics.services';
import { loadable, loadableOnChange } from '../../core/loadable';
import { COLORS, barChart } from '../../shared/charts';
import { ChartComponent } from '../../shared/components/chart.component';
import { PanelComponent } from '../../shared/components/panel.component';
import { formatInteger, formatMoney, formatPercent } from '../../shared/format';

/** Regional Analytics: region revenue & profit, ranking, state-wise and city-wise revenue. */
@Component({
  selector: 'app-regional-analytics',
  imports: [ChartComponent, PanelComponent],
  templateUrl: './regional-analytics.component.html',
})
export class RegionalAnalyticsComponent {
  private api = inject(RegionalService);
  private filterService = inject(FilterService);

  filters = loadable(this.filterService.options$);     // GET /api/filters
  regions = loadable(this.api.getPerformance());       // GET /api/regions/performance

  // ---- drill-down filters for the state & city charts ----
  readonly limits = [10, 15, 25];
  selection = signal({ region: '', state: '', stateLimit: 15, cityLimit: 15 });

  // Each chart only reloads when ITS OWN inputs change (the `equal` check skips the rest).
  private stateQuery = computed(() => ({ region: this.selection().region, limit: this.selection().stateLimit }), {
    equal: (a, b) => a.region === b.region && a.limit === b.limit,
  });
  private regionOnly = computed(() => this.selection().region);
  private cityQuery = computed(
    () => ({ region: this.selection().region, state: this.selection().state, limit: this.selection().cityLimit }),
    { equal: (a, b) => a.region === b.region && a.state === b.state && a.limit === b.limit },
  );

  states = loadableOnChange(this.stateQuery, (q) => this.api.getStates(q.region, q.limit));            // GET /api/regions/states
  stateOptions = loadableOnChange(this.regionOnly, (region) => this.api.getStates(region, 50));        // dropdown: all states of the region
  cities = loadableOnChange(this.cityQuery, (q) => this.api.getCities(q.region, q.state, q.limit));    // GET /api/regions/cities

  stateNames = computed(() => (this.stateOptions().data ?? []).map((s) => s.state).sort());

  // ---- charts ----
  regionRevenueChart = computed(() => {
    const d = this.regions().data ?? [];
    return barChart(d.map((r) => r.region), [{ label: 'Revenue', data: d.map((r) => r.sales), color: COLORS.sales }]);
  });

  regionProfitChart = computed(() => {
    const d = this.regions().data ?? [];
    return barChart(d.map((r) => r.region), [
      { label: 'Profit', data: d.map((r) => r.profit), color: COLORS.profit, signColors: true },
    ]);
  });

  stateChart = computed(() => {
    const d = this.states().data ?? [];
    return barChart(d.map((s) => s.state), [{ label: 'Revenue', data: d.map((s) => s.sales), color: COLORS.sales }], {
      horizontal: true,
    });
  });

  cityChart = computed(() => {
    const d = this.cities().data ?? [];
    return barChart(d.map((c) => `${c.city}, ${c.state}`), [{ label: 'Revenue', data: d.map((c) => c.sales), color: COLORS.sales }], {
      horizontal: true,
    });
  });

  stateChartHeight = computed(() => Math.max(260, (this.states().data?.length ?? 0) * 26));
  cityChartHeight = computed(() => Math.max(260, (this.cities().data?.length ?? 0) * 26));

  // ---- actions ----
  setRegion(region: string): void {
    this.selection.update((s) => ({ ...s, region, state: '' })); // a new region clears the state
  }
  setState(state: string): void {
    this.selection.update((s) => ({ ...s, state }));
  }
  setStateLimit(stateLimit: number): void {
    this.selection.update((s) => ({ ...s, stateLimit }));
  }
  setCityLimit(cityLimit: number): void {
    this.selection.update((s) => ({ ...s, cityLimit }));
  }

  money = formatMoney;
  int = formatInteger;
  pct = (v: number) => formatPercent(v);
}
