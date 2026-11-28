package com.salesanalytics.dto;

import java.math.BigDecimal;

/**
 * Sales grouped by region, with a rank (1 = best region).
 * Spring Data fills this interface from a native SQL query:
 * each getter matches a column alias in the SELECT (e.g. AS totalRevenue -> getTotalRevenue()).
 */
public interface RegionSales {
    String getRegion();
    BigDecimal getSales();
    BigDecimal getProfit();
    Long getOrders();
    Long getCustomers();
    BigDecimal getProfitMargin();
    Long getSalesRank();
}
