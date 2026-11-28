package com.salesanalytics.dto;

import java.math.BigDecimal;

/**
 * Sales grouped by product sub-category.
 * Spring Data fills this interface from a native SQL query:
 * each getter matches a column alias in the SELECT (e.g. AS totalRevenue -> getTotalRevenue()).
 */
public interface SubCategorySales {
    String getCategory();
    String getSubCategory();
    BigDecimal getSales();
    BigDecimal getProfit();
    Long getQuantity();
    BigDecimal getProfitMargin();
}
