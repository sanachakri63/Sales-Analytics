package com.salesanalytics.dto;

import java.math.BigDecimal;

/**
 * Sales for one day / month / quarter / year, with growth vs. the previous period.
 * Spring Data fills this interface from a native SQL query:
 * each getter matches a column alias in the SELECT (e.g. AS totalRevenue -> getTotalRevenue()).
 */
public interface PeriodSales {
    String getPeriod();
    BigDecimal getSales();
    BigDecimal getProfit();
    Long getOrders();
    BigDecimal getProfitMargin();
    BigDecimal getGrowthPercent();
}
