package com.salesanalytics.dto;

/**
 * KPI cards on the Product Analytics page.
 * Spring Data fills this interface from a native SQL query:
 * each getter matches a column alias in the SELECT (e.g. AS totalRevenue -> getTotalRevenue()).
 */
public interface ProductSummary {
    Long getTotalProducts();
    Long getUniqueProductIds();
    Long getTotalUnitsSold();
    Long getLossMakingProducts();
}
