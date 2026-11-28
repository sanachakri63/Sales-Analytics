package com.salesanalytics.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/** One row of the Orders Management table (= one order item). */
public record OrderRow(
        Integer rowId,
        String orderId,
        LocalDate orderDate,
        LocalDate shipDate,
        String customerName,
        String segment,
        String region,
        String productName,
        String category,
        BigDecimal sales,
        Integer quantity,
        BigDecimal discount,
        BigDecimal profit) {
}
