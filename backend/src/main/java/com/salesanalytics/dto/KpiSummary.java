package com.salesanalytics.dto;

import java.math.BigDecimal;

/**
 * KPI cards on the Overview dashboard.
 * Spring Data fills this interface from a native SQL query:
 * each getter matches a column alias in the SELECT (e.g. AS totalRevenue -> getTotalRevenue()).
 */
public interface KpiSummary {
    BigDecimal getTotalRevenue();
    BigDecimal getTotalProfit();
    Long getTotalOrders();
    Long getTotalCustomers();
    Long getTotalProducts();
    Long getTotalQuantity();
    BigDecimal getAverageOrderValue();
}
