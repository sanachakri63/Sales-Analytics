package com.salesanalytics.controller;

import com.salesanalytics.dto.DateRangeSummary;
import com.salesanalytics.dto.PeriodSales;
import com.salesanalytics.service.SalesService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

/** Sales Analytics endpoints. */
@RestController
@RequestMapping("/api/sales")
public class SalesController {

    private final SalesService service;

    public SalesController(SalesService service) {
        this.service = service;
    }

    /** GET /api/sales/daily?startDate=2017-10-01&endDate=2017-12-31 (defaults to the last 90 days of data) */
    @GetMapping("/daily")
    public List<PeriodSales> daily(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return service.getDailySales(startDate, endDate);
    }

    /** GET /api/sales/monthly */
    @GetMapping("/monthly")
    public List<PeriodSales> monthly() {
        return service.getMonthlySales();
    }

    /** GET /api/sales/quarterly */
    @GetMapping("/quarterly")
    public List<PeriodSales> quarterly() {
        return service.getQuarterlySales();
    }

    /** GET /api/sales/yearly */
    @GetMapping("/yearly")
    public List<PeriodSales> yearly() {
        return service.getYearlySales();
    }

    /** GET /api/sales/summary?startDate=2017-01-01&endDate=2017-03-31 */
    @GetMapping("/summary")
    public DateRangeSummary summary(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return service.getRangeSummary(startDate, endDate);
    }
}
