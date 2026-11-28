package com.salesanalytics.controller;

import com.salesanalytics.dto.*;
import com.salesanalytics.service.ProductService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Product Analytics endpoints. */
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    /** GET /api/products?search=chair&category=Furniture&sortBy=revenue&direction=desc&page=0&size=10 */
    @GetMapping
    public PageResponse<ProductRow> products(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String subCategory,
            @RequestParam(defaultValue = "revenue") String sortBy,
            @RequestParam(defaultValue = "desc") String direction,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return service.searchProducts(search, category, subCategory, sortBy, direction, page, size);
    }

    /** GET /api/products/summary */
    @GetMapping("/summary")
    public ProductSummary summary() {
        return service.getSummary();
    }

    /** GET /api/products/best-selling?limit=10  (by units sold) */
    @GetMapping("/best-selling")
    public List<TopProduct> bestSelling(@RequestParam(defaultValue = "10") int limit) {
        return service.getBestSelling(limit);
    }

    /** GET /api/products/top-revenue?limit=10 */
    @GetMapping("/top-revenue")
    public List<TopProduct> topRevenue(@RequestParam(defaultValue = "10") int limit) {
        return service.getTopRevenue(limit);
    }

    /** GET /api/products/top-profit?limit=10 */
    @GetMapping("/top-profit")
    public List<TopProduct> topProfit(@RequestParam(defaultValue = "10") int limit) {
        return service.getTopProfit(limit);
    }

    /** GET /api/products/lowest-profit?limit=10 */
    @GetMapping("/lowest-profit")
    public List<TopProduct> lowestProfit(@RequestParam(defaultValue = "10") int limit) {
        return service.getLowestProfit(limit);
    }

    /** GET /api/products/category-performance */
    @GetMapping("/category-performance")
    public List<CategorySales> categoryPerformance() {
        return service.getCategoryPerformance();
    }

    /** GET /api/products/subcategory-performance */
    @GetMapping("/subcategory-performance")
    public List<SubCategorySales> subCategoryPerformance() {
        return service.getSubCategoryPerformance();
    }
}
