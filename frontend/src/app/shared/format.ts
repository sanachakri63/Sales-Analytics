/** Number formatting used by KPI cards, tables and chart tooltips. */

const money = new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD', maximumFractionDigits: 0 });
const money2 = new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD', minimumFractionDigits: 2, maximumFractionDigits: 2 });
const moneyCompact = new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD', notation: 'compact', maximumFractionDigits: 1 });
const integer = new Intl.NumberFormat('en-US', { maximumFractionDigits: 0 });
const decimal = new Intl.NumberFormat('en-US', { maximumFractionDigits: 2 });

/** $2,297,201 */
export const formatMoney = (v: number | null | undefined) => (v == null ? '–' : money.format(v));
/** $458.61 */
export const formatMoney2 = (v: number | null | undefined) => (v == null ? '–' : money2.format(v));
/** $2.3M (chart axes) */
export const formatMoneyCompact = (v: number | null | undefined) => (v == null ? '–' : moneyCompact.format(v));
/** 37,873 */
export const formatInteger = (v: number | null | undefined) => (v == null ? '–' : integer.format(v));
/** 3.79 */
export const formatDecimal = (v: number | null | undefined) => (v == null ? '–' : decimal.format(v));
/** 12.5% or +12.5% */
export const formatPercent = (v: number | null | undefined, signed = false) =>
  v == null ? '–' : `${signed && v > 0 ? '+' : ''}${decimal.format(v)}%`;
