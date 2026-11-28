package com.salesanalytics.repository;

import com.salesanalytics.dto.*;
import com.salesanalytics.entity.OrderItem;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * SQL for the Overview dashboard.
 *
 * Extending Spring Data's Repository lets us write each query once in @Query;
 * Spring creates the implementation at startup. nativeQuery = true means the
 * text is plain MySQL, sent to the database exactly as written.
 */
public interface DashboardRepository extends Repository<OrderItem, Integer> {

    @Query(value = """
            SELECT ROUND(SUM(oi.sales), 2)                               AS totalRevenue,
                   ROUND(SUM(oi.profit), 2)                              AS totalProfit,
                   COUNT(DISTINCT oi.order_id)                           AS totalOrders,
                   COUNT(DISTINCT o.customer_id)                         AS totalCustomers,
                   COUNT(DISTINCT oi.product_key)                        AS totalProducts,
                   SUM(oi.quantity)                                      AS totalQuantity,
                   ROUND(SUM(oi.sales) / COUNT(DISTINCT oi.order_id), 2) AS averageOrderValue
            FROM order_items oi
            JOIN orders o ON o.order_id = oi.order_id
            """, nativeQuery = true)
    KpiSummary findKpis();

    @Query(value = """
            SELECT DATE_FORMAT(o.order_date, '%Y-%m') AS month,
                   ROUND(SUM(oi.sales), 2)           AS sales,
                   ROUND(SUM(oi.profit), 2)          AS profit,
                   COUNT(DISTINCT o.order_id)        AS orders
            FROM order_items oi
            JOIN orders o ON o.order_id = oi.order_id
            GROUP BY month
            ORDER BY month
            """, nativeQuery = true)
    List<MonthlyTrend> findMonthlyTrend();

    @Query(value = """
            SELECT c.category_name                                  AS category,
                   ROUND(SUM(oi.sales), 2)                          AS sales,
                   ROUND(SUM(oi.profit), 2)                         AS profit,
                   SUM(oi.quantity)                                 AS quantity,
                   COUNT(DISTINCT oi.order_id)                      AS orders,
                   ROUND(SUM(oi.profit) / SUM(oi.sales) * 100, 2)   AS profitMargin
            FROM order_items oi
            JOIN products   p ON p.product_key = oi.product_key
            JOIN categories c ON c.category_id = p.category_id
            GROUP BY c.category_name
            ORDER BY sales DESC
            """, nativeQuery = true)
    List<CategorySales> findCategorySales();

    @Query(value = """
            SELECT c.category_name                                  AS category,
                   c.sub_category                                   AS subCategory,
                   ROUND(SUM(oi.sales), 2)                          AS sales,
                   ROUND(SUM(oi.profit), 2)                         AS profit,
                   SUM(oi.quantity)                                 AS quantity,
                   ROUND(SUM(oi.profit) / SUM(oi.sales) * 100, 2)   AS profitMargin
            FROM order_items oi
            JOIN products   p ON p.product_key = oi.product_key
            JOIN categories c ON c.category_id = p.category_id
            GROUP BY c.category_name, c.sub_category
            ORDER BY sales DESC
            """, nativeQuery = true)
    List<SubCategorySales> findSubCategorySales();

    @Query(value = """
            SELECT r.region_name                                    AS region,
                   ROUND(SUM(oi.sales), 2)                          AS sales,
                   ROUND(SUM(oi.profit), 2)                         AS profit,
                   COUNT(DISTINCT o.order_id)                       AS orders,
                   COUNT(DISTINCT o.customer_id)                    AS customers,
                   ROUND(SUM(oi.profit) / SUM(oi.sales) * 100, 2)   AS profitMargin,
                   RANK() OVER (ORDER BY SUM(oi.sales) DESC)        AS salesRank
            FROM order_items oi
            JOIN orders  o ON o.order_id  = oi.order_id
            JOIN regions r ON r.region_id = o.region_id
            GROUP BY r.region_name
            ORDER BY sales DESC
            """, nativeQuery = true)
    List<RegionSales> findRegionSales();

    @Query(value = """
            SELECT p.product_id                  AS productId,
                   p.product_name                AS productName,
                   c.category_name               AS category,
                   c.sub_category                AS subCategory,
                   ROUND(SUM(oi.sales), 2)       AS revenue,
                   ROUND(SUM(oi.profit), 2)      AS profit,
                   SUM(oi.quantity)              AS unitsSold,
                   COUNT(DISTINCT oi.order_id)   AS orders
            FROM order_items oi
            JOIN products   p ON p.product_key = oi.product_key
            JOIN categories c ON c.category_id = p.category_id
            GROUP BY p.product_key, p.product_id, p.product_name, c.category_name, c.sub_category
            ORDER BY revenue DESC
            LIMIT :limit
            """, nativeQuery = true)
    List<TopProduct> findTopProductsByRevenue(@Param("limit") int limit);

    @Query(value = """
            SELECT cu.customer_id                AS customerId,
                   cu.customer_name              AS customerName,
                   cu.segment                    AS segment,
                   ROUND(SUM(oi.sales), 2)       AS revenue,
                   ROUND(SUM(oi.profit), 2)      AS profit,
                   COUNT(DISTINCT o.order_id)    AS orders
            FROM order_items oi
            JOIN orders    o  ON o.order_id     = oi.order_id
            JOIN customers cu ON cu.customer_id = o.customer_id
            GROUP BY cu.customer_id, cu.customer_name, cu.segment
            ORDER BY revenue DESC
            LIMIT :limit
            """, nativeQuery = true)
    List<TopCustomer> findTopCustomersByRevenue(@Param("limit") int limit);
}
