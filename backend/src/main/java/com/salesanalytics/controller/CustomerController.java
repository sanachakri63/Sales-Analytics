package com.salesanalytics.controller;

import com.salesanalytics.dto.*;
import com.salesanalytics.service.CustomerService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Customer Analytics endpoints. */
@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService service;

    public CustomerController(CustomerService service) {
        this.service = service;
    }

    /** GET /api/customers?search=adams&segment=Consumer&sortBy=profit&direction=desc&page=0&size=10 */
    @GetMapping
    public PageResponse<CustomerRow> customers(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String segment,
            @RequestParam(defaultValue = "revenue") String sortBy,
            @RequestParam(defaultValue = "desc") String direction,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return service.searchCustomers(search, segment, sortBy, direction, page, size);
    }

    /** GET /api/customers/summary */
    @GetMapping("/summary")
    public CustomerSummary summary() {
        return service.getSummary();
    }

    /** GET /api/customers/top?limit=10 */
    @GetMapping("/top")
    public List<TopCustomer> top(@RequestParam(defaultValue = "10") int limit) {
        return service.getTopCustomers(limit);
    }

    /** GET /api/customers/segment-sales */
    @GetMapping("/segment-sales")
    public List<SegmentSales> segmentSales() {
        return service.getSegmentSales();
    }
}
