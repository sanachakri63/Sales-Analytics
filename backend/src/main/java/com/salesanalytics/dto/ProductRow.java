package com.salesanalytics.dto;

import java.math.BigDecimal;

/** One row of the paginated products table. */
public record ProductRow(
        String productId,
        String productName,
        String category,
        String subCategory,
        BigDecimal revenue,
        BigDecimal profit,
        Long unitsSold,
        Long orders) {
}
