package com.salesanalytics.dto;

import java.math.BigDecimal;

/**
 * One customer with their totals (used by the top-N customer lists).
 * Spring Data fills this interface from a native SQL query:
 * each getter matches a column alias in the SELECT (e.g. AS totalRevenue -> getTotalRevenue()).
 */
public interface TopCustomer {
    String getCustomerId();
    String getCustomerName();
    String getSegment();
    BigDecimal getRevenue();
    BigDecimal getProfit();
    Long getOrders();
}
