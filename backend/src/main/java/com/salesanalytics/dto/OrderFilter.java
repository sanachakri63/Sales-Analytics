package com.salesanalytics.dto;

import java.time.LocalDate;

/** The search / filter values typed by the user on the Orders page. All optional. */
public record OrderFilter(
        String orderId,
        String customerName,
        String region,
        String category,
        LocalDate startDate,
        LocalDate endDate) {
}
