package com.salesanalytics.repository;

import com.salesanalytics.dto.CustomerSummary;
import com.salesanalytics.dto.SegmentSales;
import com.salesanalytics.entity.OrderItem;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

import java.util.List;

/** SQL for the Customer Analytics page. */
public interface CustomerAnalyticsRepository extends Repository<OrderItem, Integer> {

    /** Inner query = one row per customer; outer query = averages over those rows. */
    @Query(value = """
            SELECT COUNT(*)                                      AS totalCustomers,
                   ROUND(AVG(t.revenue), 2)                      AS averageRevenuePerCustomer,
                   ROUND(AVG(t.orders), 2)                       AS averageOrdersPerCustomer,
                   SUM(CASE WHEN t.profit < 0 THEN 1 ELSE 0 END) AS lossMakingCustomers
            FROM (
                SELECT o.customer_id,
                       SUM(oi.sales)              AS revenue,
                       SUM(oi.profit)             AS profit,
                       COUNT(DISTINCT o.order_id) AS orders
                FROM order_items oi
                JOIN orders o ON o.order_id = oi.order_id
                GROUP BY o.customer_id
            ) t
            """, nativeQuery = true)
    CustomerSummary findSummary();

    @Query(value = """
            SELECT cu.segment                       AS segment,
                   ROUND(SUM(oi.sales), 2)          AS sales,
                   ROUND(SUM(oi.profit), 2)         AS profit,
                   COUNT(DISTINCT cu.customer_id)   AS customers,
                   COUNT(DISTINCT o.order_id)       AS orders
            FROM order_items oi
            JOIN orders    o  ON o.order_id     = oi.order_id
            JOIN customers cu ON cu.customer_id = o.customer_id
            GROUP BY cu.segment
            ORDER BY sales DESC
            """, nativeQuery = true)
    List<SegmentSales> findSegmentSales();
}
