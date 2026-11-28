package com.salesanalytics.service;

import com.salesanalytics.dto.*;
import com.salesanalytics.repository.DashboardRepository;
import com.salesanalytics.repository.ListingRepository;
import com.salesanalytics.repository.ProductAnalyticsRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/** Product Analytics. */
@Service
public class ProductService {

    private final ProductAnalyticsRepository productRepository;
    private final DashboardRepository dashboardRepository;
    private final ListingRepository listingRepository;

    public ProductService(ProductAnalyticsRepository productRepository,
                          DashboardRepository dashboardRepository,
                          ListingRepository listingRepository) {
        this.productRepository = productRepository;
        this.dashboardRepository = dashboardRepository;
        this.listingRepository = listingRepository;
    }

    public PageResponse<ProductRow> searchProducts(String search, String category, String subCategory,
                                                   String sortBy, String direction, int page, int size) {
        RequestValidator.validatePage(page, size);
        String column = RequestValidator.resolveSortColumn(sortBy, SortOptions.PRODUCTS);
        String dir = RequestValidator.resolveDirection(direction);
        return listingRepository.findProducts(search, category, subCategory, column, dir, page, size);
    }

    public ProductSummary getSummary() {
        return productRepository.findSummary();
    }

    public List<TopProduct> getBestSelling(int limit) {
        RequestValidator.validateLimit(limit);
        return productRepository.findBestSelling(limit);
    }

    public List<TopProduct> getTopRevenue(int limit) {
        RequestValidator.validateLimit(limit);
        return dashboardRepository.findTopProductsByRevenue(limit);
    }

    public List<TopProduct> getTopProfit(int limit) {
        RequestValidator.validateLimit(limit);
        return productRepository.findHighestProfit(limit);
    }

    public List<TopProduct> getLowestProfit(int limit) {
        RequestValidator.validateLimit(limit);
        return productRepository.findLowestProfit(limit);
    }

    public List<CategorySales> getCategoryPerformance() {
        return dashboardRepository.findCategorySales();
    }

    public List<SubCategorySales> getSubCategoryPerformance() {
        return dashboardRepository.findSubCategorySales();
    }
}
