package com.salesanalytics.dto;

import java.math.BigDecimal;

/**
 * KPI cards on the Customer Analytics page.
 * Spring Data fills this interface from a native SQL query:
 * each getter matches a column alias in the SELECT (e.g. AS totalRevenue -> getTotalRevenue()).
 */
public interface CustomerSummary {
    Long getTotalCustomers();
    BigDecimal getAverageRevenuePerCustomer();
    BigDecimal getAverageOrdersPerCustomer();
    Long getLossMakingCustomers();
}
