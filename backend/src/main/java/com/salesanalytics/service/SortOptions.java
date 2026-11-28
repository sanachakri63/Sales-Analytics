package com.salesanalytics.service;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The ONLY columns each table may be sorted by.
 * key   = what Angular sends in ?sortBy=...
 * value = the SQL expression written into ORDER BY
 */
public final class SortOptions {

    private SortOptions() { }

    public static final Map<String, String> ORDERS = ordered(
            "orderDate", "o.order_date",
            "shipDate", "o.ship_date",
            "orderId", "o.order_id",
            "customerName", "c.customer_name",
            "sales", "oi.sales",
            "quantity", "oi.quantity",
            "discount", "oi.discount",
            "profit", "oi.profit");

    public static final Map<String, String> PRODUCTS = ordered(
            "revenue", "revenue",
            "profit", "profit",
            "unitsSold", "units_sold",
            "orders", "order_count",
            "productName", "p.product_name");

    public static final Map<String, String> CUSTOMERS = ordered(
            "revenue", "revenue",
            "profit", "profit",
            "orders", "order_count",
            "unitsSold", "units_sold",
            "customerName", "c.customer_name");

    private static Map<String, String> ordered(String... pairs) {
        Map<String, String> map = new LinkedHashMap<>();
        for (int i = 0; i < pairs.length; i += 2) {
            map.put(pairs[i], pairs[i + 1]);
        }
        return Collections.unmodifiableMap(map);
    }
}
