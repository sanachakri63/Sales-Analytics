package com.salesanalytics.controller;

import com.salesanalytics.dto.OrderFilter;
import com.salesanalytics.dto.OrderRow;
import com.salesanalytics.dto.PageResponse;
import com.salesanalytics.service.OrderService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

/**
 * GET /api/orders
 *   ?orderId=CA-2017      (contains)
 *   &customerName=Claire  (contains)
 *   &region=West
 *   &category=Technology
 *   &startDate=2017-01-01&endDate=2017-12-31   (yyyy-MM-dd)
 *   &sortBy=sales&direction=desc
 *   &page=0&size=10
 * Every parameter is optional.
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService service;

    public OrderController(OrderService service) {
        this.service = service;
    }

    @GetMapping
    public PageResponse<OrderRow> orders(
            @RequestParam(required = false) String orderId,
            @RequestParam(required = false) String customerName,
            @RequestParam(required = false) String region,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "orderDate") String sortBy,
            @RequestParam(defaultValue = "desc") String direction,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        OrderFilter filter = new OrderFilter(orderId, customerName, region, category, startDate, endDate);
        return service.searchOrders(filter, sortBy, direction, page, size);
    }
}
