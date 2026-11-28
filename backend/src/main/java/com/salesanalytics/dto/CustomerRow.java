package com.salesanalytics.dto;

import java.math.BigDecimal;

/** One row of the paginated customers table (customer-wise revenue & profit). */
public record CustomerRow(
        String customerId,
        String customerName,
        String segment,
        BigDecimal revenue,
        BigDecimal profit,
        Long orders,
        Long unitsSold) {
}
