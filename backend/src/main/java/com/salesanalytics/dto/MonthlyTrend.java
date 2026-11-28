package com.salesanalytics.dto;

import java.math.BigDecimal;

/**
 * One point of the monthly sales / profit trend charts.
 * Spring Data fills this interface from a native SQL query:
 * each getter matches a column alias in the SELECT (e.g. AS totalRevenue -> getTotalRevenue()).
 */
public interface MonthlyTrend {
    String getMonth();
    BigDecimal getSales();
    BigDecimal getProfit();
    Long getOrders();
}
