package com.salesanalytics.controller;

import com.salesanalytics.dto.*;
import com.salesanalytics.service.DashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Overview dashboard endpoints.
 * A controller only: (1) maps a URL, (2) reads parameters, (3) calls the service,
 * (4) returns the result, which Spring converts to JSON automatically.
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService service;

    public DashboardController(DashboardService service) {
        this.service = service;
    }

    /** GET /api/dashboard/kpis */
    @GetMapping("/kpis")
    public KpiSummary kpis() {
        return service.getKpis();
    }

    /** GET /api/dashboard/monthly-sales  (sales AND profit per month) */
    @GetMapping("/monthly-sales")
    public List<MonthlyTrend> monthlySales() {
        return service.getMonthlySales();
    }

    /** GET /api/dashboard/category-sales */
    @GetMapping("/category-sales")
    public List<CategorySales> categorySales() {
        return service.getCategorySales();
    }

    /** GET /api/dashboard/subcategory-sales */
    @GetMapping("/subcategory-sales")
    public List<SubCategorySales> subCategorySales() {
        return service.getSubCategorySales();
    }

    /** GET /api/dashboard/region-sales */
    @GetMapping("/region-sales")
    public List<RegionSales> regionSales() {
        return service.getRegionSales();
    }

    /** GET /api/dashboard/top-products?limit=10 */
    @GetMapping("/top-products")
    public List<TopProduct> topProducts(@RequestParam(defaultValue = "10") int limit) {
        return service.getTopProducts(limit);
    }

    /** GET /api/dashboard/top-customers?limit=10 */
    @GetMapping("/top-customers")
    public List<TopCustomer> topCustomers(@RequestParam(defaultValue = "10") int limit) {
        return service.getTopCustomers(limit);
    }
}
