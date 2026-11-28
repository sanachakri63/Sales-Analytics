package com.salesanalytics.service;

import com.salesanalytics.dto.OrderFilter;
import com.salesanalytics.dto.OrderRow;
import com.salesanalytics.dto.PageResponse;
import com.salesanalytics.repository.ListingRepository;
import org.springframework.stereotype.Service;

/** Orders Management: validate the request, then let MySQL filter, sort and paginate. */
@Service
public class OrderService {

    private final ListingRepository listingRepository;

    public OrderService(ListingRepository listingRepository) {
        this.listingRepository = listingRepository;
    }

    public PageResponse<OrderRow> searchOrders(OrderFilter filter, String sortBy, String direction,
                                               int page, int size) {
        RequestValidator.validatePage(page, size);
        RequestValidator.validateDateRange(filter.startDate(), filter.endDate());
        String column = RequestValidator.resolveSortColumn(sortBy, SortOptions.ORDERS);
        String dir = RequestValidator.resolveDirection(direction);
        return listingRepository.findOrders(filter, column, dir, page, size);
    }
}
