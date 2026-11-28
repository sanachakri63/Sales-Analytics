package com.salesanalytics.repository;

import com.salesanalytics.dto.ProductSummary;
import com.salesanalytics.dto.TopProduct;
import com.salesanalytics.entity.OrderItem;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.List;

/** SQL for the Product Analytics page. */
public interface ProductAnalyticsRepository extends Repository<OrderItem, Integer> {

    /** Shared SELECT + GROUP BY for "one row per product". */
    String PRODUCT_TOTALS = """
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
            """;

    @Query(value = """
            SELECT (SELECT COUNT(*) FROM products)                     AS totalProducts,
                   (SELECT COUNT(DISTINCT product_id) FROM products)   AS uniqueProductIds,
                   (SELECT SUM(quantity) FROM order_items)             AS totalUnitsSold,
                   (SELECT COUNT(*) FROM (
                        SELECT product_key FROM order_items
                        GROUP BY product_key
                        HAVING SUM(profit) < 0) loss)                  AS lossMakingProducts
            """, nativeQuery = true)
    ProductSummary findSummary();

    /** Best-selling = most UNITS sold. */
    @Query(value = PRODUCT_TOTALS + " ORDER BY unitsSold DESC, revenue DESC LIMIT :limit", nativeQuery = true)
    List<TopProduct> findBestSelling(@Param("limit") int limit);

    @Query(value = PRODUCT_TOTALS + " ORDER BY profit DESC LIMIT :limit", nativeQuery = true)
    List<TopProduct> findHighestProfit(@Param("limit") int limit);

    @Query(value = PRODUCT_TOTALS + " ORDER BY profit ASC LIMIT :limit", nativeQuery = true)
    List<TopProduct> findLowestProfit(@Param("limit") int limit);
}
