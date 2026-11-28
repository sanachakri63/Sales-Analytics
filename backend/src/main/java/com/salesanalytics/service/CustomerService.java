package com.salesanalytics.service;

import com.salesanalytics.dto.*;
import com.salesanalytics.repository.CustomerAnalyticsRepository;
import com.salesanalytics.repository.DashboardRepository;
import com.salesanalytics.repository.ListingRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/** Customer Analytics. */
@Service
public class CustomerService {

    private final CustomerAnalyticsRepository customerRepository;
    private final DashboardRepository dashboardRepository;
    private final ListingRepository listingRepository;

    public CustomerService(CustomerAnalyticsRepository customerRepository,
                           DashboardRepository dashboardRepository,
                           ListingRepository listingRepository) {
        this.customerRepository = customerRepository;
        this.dashboardRepository = dashboardRepository;
        this.listingRepository = listingRepository;
    }

    public PageResponse<CustomerRow> searchCustomers(String search, String segment, String sortBy,
                                                     String direction, int page, int size) {
        RequestValidator.validatePage(page, size);
        String column = RequestValidator.resolveSortColumn(sortBy, SortOptions.CUSTOMERS);
        String dir = RequestValidator.resolveDirection(direction);
        return listingRepository.findCustomers(search, segment, column, dir, page, size);
    }

    public CustomerSummary getSummary() {
        return customerRepository.findSummary();
    }

    public List<TopCustomer> getTopCustomers(int limit) {
        RequestValidator.validateLimit(limit);
        return dashboardRepository.findTopCustomersByRevenue(limit);
    }

    public List<SegmentSales> getSegmentSales() {
        return customerRepository.findSegmentSales();
    }
}
