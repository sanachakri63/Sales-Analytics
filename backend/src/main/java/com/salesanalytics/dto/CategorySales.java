package com.salesanalytics.dto;

import java.math.BigDecimal;

/**
 * Sales grouped by product category.
 * Spring Data fills this interface from a native SQL query:
 * each getter matches a column alias in the SELECT (e.g. AS totalRevenue -> getTotalRevenue()).
 */
public interface CategorySales {
    String getCategory();
    BigDecimal getSales();
    BigDecimal getProfit();
    Long getQuantity();
    Long getOrders();
    BigDecimal getProfitMargin();
}
