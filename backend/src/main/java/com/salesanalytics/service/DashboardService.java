package com.salesanalytics.service;

import com.salesanalytics.dto.*;
import com.salesanalytics.repository.DashboardRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Overview dashboard. The service only validates input and calls the repository:
 * all the maths happens in MySQL.
 */
@Service
public class DashboardService {

    private final DashboardRepository repository;

    public DashboardService(DashboardRepository repository) {
        this.repository = repository;
    }

    public KpiSummary getKpis() {
        return repository.findKpis();
    }

    public List<MonthlyTrend> getMonthlySales() {
        return repository.findMonthlyTrend();
    }

    public List<CategorySales> getCategorySales() {
        return repository.findCategorySales();
    }

    public List<SubCategorySales> getSubCategorySales() {
        return repository.findSubCategorySales();
    }

    public List<RegionSales> getRegionSales() {
        return repository.findRegionSales();
    }

    public List<TopProduct> getTopProducts(int limit) {
        RequestValidator.validateLimit(limit);
        return repository.findTopProductsByRevenue(limit);
    }

    public List<TopCustomer> getTopCustomers(int limit) {
        RequestValidator.validateLimit(limit);
        return repository.findTopCustomersByRevenue(limit);
    }
}
