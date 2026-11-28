package com.salesanalytics.dto;

import java.time.LocalDate;
import java.util.List;

/** Everything Angular needs to fill its dropdowns and date pickers. */
public record FilterOptions(
        List<String> regions,
        List<String> categories,
        List<CategoryOption> subCategories,
        List<String> segments,
        LocalDate minOrderDate,
        LocalDate maxOrderDate) {
}
