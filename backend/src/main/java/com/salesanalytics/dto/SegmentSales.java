package com.salesanalytics.dto;

import java.math.BigDecimal;

/**
 * Sales grouped by customer segment (Consumer, Corporate, Home Office).
 * Spring Data fills this interface from a native SQL query:
 * each getter matches a column alias in the SELECT (e.g. AS totalRevenue -> getTotalRevenue()).
 */
public interface SegmentSales {
    String getSegment();
    BigDecimal getSales();
    BigDecimal getProfit();
    Long getCustomers();
    Long getOrders();
}
