package com.salesanalytics.dto;

import java.math.BigDecimal;

/**
 * Sales grouped by city.
 * Spring Data fills this interface from a native SQL query:
 * each getter matches a column alias in the SELECT (e.g. AS totalRevenue -> getTotalRevenue()).
 */
public interface CitySales {
    String getCity();
    String getState();
    BigDecimal getSales();
    BigDecimal getProfit();
    Long getOrders();
}
