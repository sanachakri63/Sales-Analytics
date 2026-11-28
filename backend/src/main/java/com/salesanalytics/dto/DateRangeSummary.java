package com.salesanalytics.dto;

import java.math.BigDecimal;

/**
 * Totals for a date range ("sales between two dates").
 * Spring Data fills this interface from a native SQL query:
 * each getter matches a column alias in the SELECT (e.g. AS totalRevenue -> getTotalRevenue()).
 */
public interface DateRangeSummary {
    BigDecimal getSales();
    BigDecimal getProfit();
    Long getOrders();
    Long getQuantity();
    BigDecimal getAverageOrderValue();
}
