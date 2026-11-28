package com.salesanalytics.dto;

import java.math.BigDecimal;

/**
 * One product with its totals (used by the top-N product lists).
 * Spring Data fills this interface from a native SQL query:
 * each getter matches a column alias in the SELECT (e.g. AS totalRevenue -> getTotalRevenue()).
 */
public interface TopProduct {
    String getProductId();
    String getProductName();
    String getCategory();
    String getSubCategory();
    BigDecimal getRevenue();
    BigDecimal getProfit();
    Long getUnitsSold();
    Long getOrders();
}
