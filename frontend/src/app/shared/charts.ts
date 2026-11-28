import { ChartConfiguration } from 'chart.js';
import { formatInteger, formatMoney2, formatMoneyCompact, formatPercent } from './format';

/**
 * Chart colours. Each MEASURE keeps one colour everywhere in the app,
 * so "blue" always means Sales and "aqua" always means Profit.
 * Negative values (losses, falling growth) are drawn in red.
 */
export const COLORS = {
  sales: '#2a78d6',
  profit: '#1baf7a',
  units: '#6250d6',
  negative: '#e34948',
  grid: '#e1e0d9',
  axis: '#c3c2b7',
  muted: '#898781',
  ink: '#52514e',
};

export type ValueFormat = 'money' | 'integer' | 'percent';

export interface Series {
  label: string;
  data: number[];
  color: string;
  /** Colour bars below zero red (profit, growth). */
  signColors?: boolean;
}

const formatters: Record<ValueFormat, (v: number) => string> = {
  money: (v) => formatMoney2(v),
  integer: (v) => formatInteger(v),
  percent: (v) => formatPercent(v, true),
};

const axisFormatters: Record<ValueFormat, (v: number) => string> = {
  money: (v) => formatMoneyCompact(v),
  integer: (v) => formatInteger(v),
  percent: (v) => `${v}%`,
};

/** Shortens long product names on the axis; the tooltip still shows the full name. */
function truncate(label: string, max = 28): string {
  return label.length > max ? label.slice(0, max - 1) + '…' : label;
}

function baseOptions(format: ValueFormat, legend: boolean, horizontal: boolean) {
  const valueAxis = {
    beginAtZero: true,
    grid: { color: COLORS.grid },
    border: { display: false },
    ticks: { color: COLORS.muted, callback: (v: string | number) => axisFormatters[format](Number(v)) },
  };
  const categoryAxis = {
    grid: { display: false },
    border: { color: COLORS.axis },
    ticks: {
      color: COLORS.muted,
      autoSkip: !horizontal,
      maxRotation: 0,
      callback(this: { getLabelForValue(v: number): string }, v: string | number) {
        return truncate(String(this.getLabelForValue(Number(v))));
      },
    },
  };
  return {
    responsive: true,
    maintainAspectRatio: false,
    indexAxis: horizontal ? ('y' as const) : ('x' as const),
    interaction: { mode: 'index' as const, intersect: false },
    plugins: {
      legend: {
        display: legend,
        position: 'top' as const,
        align: 'end' as const,
        labels: { color: COLORS.ink, boxWidth: 12, boxHeight: 12, useBorderRadius: true, borderRadius: 3 },
      },
      tooltip: {
        backgroundColor: '#0b0b0b',
        padding: 10,
        cornerRadius: 6,
        callbacks: {
          label: (item: { dataset: { label?: string }; raw: unknown }) =>
            ` ${item.dataset.label}: ${formatters[format](Number(item.raw))}`,
        },
      },
    },
    scales: horizontal ? { x: valueAxis, y: categoryAxis } : { x: categoryAxis, y: valueAxis },
  };
}

/** Bar chart. Several series = grouped bars that share ONE value axis. */
export function barChart(
  labels: string[],
  series: Series[],
  opts: { format?: ValueFormat; horizontal?: boolean } = {},
): ChartConfiguration<'bar'> {
  const format = opts.format ?? 'money';
  const horizontal = opts.horizontal ?? false;
  return {
    type: 'bar',
    data: {
      labels,
      datasets: series.map((s) => ({
        label: s.label,
        data: s.data,
        backgroundColor: s.signColors ? s.data.map((v) => (v < 0 ? COLORS.negative : s.color)) : s.color,
        borderRadius: 4,
        borderSkipped: 'start' as const,
        maxBarThickness: 28,
        categoryPercentage: 0.8,
        barPercentage: 0.9,
      })),
    },
    options: baseOptions(format, series.length > 1, horizontal),
  };
}

/** Line chart for trends over time. */
export function lineChart(
  labels: string[],
  series: Series[],
  opts: { format?: ValueFormat; fill?: boolean } = {},
): ChartConfiguration<'line'> {
  const format = opts.format ?? 'money';
  const options = baseOptions(format, series.length > 1, false);
  // a trend line does not have to start at 0 (profit can be negative)
  (options.scales.y as { beginAtZero: boolean }).beginAtZero = false;
  return {
    type: 'line',
    data: {
      labels,
      datasets: series.map((s) => ({
        label: s.label,
        data: s.data,
        borderColor: s.color,
        backgroundColor: s.color + '1f',
        fill: opts.fill ?? false,
        borderWidth: 2,
        tension: 0.25,
        pointRadius: 0,
        pointHoverRadius: 5,
        pointHoverBackgroundColor: s.color,
        pointHoverBorderColor: '#ffffff',
        pointHoverBorderWidth: 2,
      })),
    },
    options,
  };
}
