import { Component, Input } from '@angular/core';

/**
 * One KPI tile: icon, label, big value and an optional hint line.
 * Usage: <app-kpi-card label="Total Revenue" [value]="formatMoney(k.totalRevenue)" icon="bi-cash-stack" />
 */
@Component({
  selector: 'app-kpi-card',
  template: `
    <div class="kpi-card h-100">
      <div class="kpi-icon"><i class="bi" [class]="icon"></i></div>
      <div class="min-w-0">
        <div class="kpi-label">{{ label }}</div>
        @if (loading) {
          <div class="placeholder-glow"><span class="placeholder col-8 kpi-placeholder"></span></div>
        } @else {
          <div class="kpi-value" [class.text-danger]="negative">{{ value }}</div>
        }
        @if (hint) {
          <div class="kpi-hint">{{ hint }}</div>
        }
      </div>
    </div>
  `,
})
export class KpiCardComponent {
  @Input({ required: true }) label!: string;
  @Input() value: string | null = null;
  @Input() hint = '';
  @Input() icon = 'bi-graph-up';
  @Input() loading = false;
  @Input() negative = false;
}
