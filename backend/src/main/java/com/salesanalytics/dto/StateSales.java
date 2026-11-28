package com.salesanalytics.dto;

import java.math.BigDecimal;

/**
 * Sales grouped by US state.
 * Spring Data fills this interface from a native SQL query:
 * each getter matches a column alias in the SELECT (e.g. AS totalRevenue -> getTotalRevenue()).
 */
public interface StateSales {
    String getState();
    String getRegion();
    BigDecimal getSales();
    BigDecimal getProfit();
    Long getOrders();
}
