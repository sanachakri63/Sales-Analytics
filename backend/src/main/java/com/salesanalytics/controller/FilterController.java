package com.salesanalytics.controller;

import com.salesanalytics.dto.FilterOptions;
import com.salesanalytics.service.FilterService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** GET /api/filters -> regions, categories, segments and the date range of the data. */
@RestController
@RequestMapping("/api/filters")
public class FilterController {

    private final FilterService service;

    public FilterController(FilterService service) {
        this.service = service;
    }

    @GetMapping
    public FilterOptions filters() {
        return service.getFilterOptions();
    }
}
