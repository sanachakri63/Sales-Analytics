package com.salesanalytics.repository;

import com.salesanalytics.dto.CitySales;
import com.salesanalytics.dto.StateSales;
import com.salesanalytics.entity.OrderItem;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * SQL for the Regional Analytics page.
 * "(:region IS NULL OR r.region_name = :region)" makes a filter optional:
 * when Angular sends no region, the condition is always true.
 * (Region-wise totals come from DashboardRepository.findRegionSales.)
 */
public interface RegionalAnalyticsRepository extends Repository<OrderItem, Integer> {

    @Query(value = """
            SELECT o.state                       AS state,
                   r.region_name                 AS region,
                   ROUND(SUM(oi.sales), 2)       AS sales,
                   ROUND(SUM(oi.profit), 2)      AS profit,
                   COUNT(DISTINCT o.order_id)    AS orders
            FROM order_items oi
            JOIN orders  o ON o.order_id  = oi.order_id
            JOIN regions r ON r.region_id = o.region_id
            WHERE (:region IS NULL OR r.region_name = :region)
            GROUP BY o.state, r.region_name
            ORDER BY sales DESC
            LIMIT :limit
            """, nativeQuery = true)
    List<StateSales> findStateSales(@Param("region") String region, @Param("limit") int limit);

    @Query(value = """
            SELECT o.city                        AS city,
                   o.state                       AS state,
                   ROUND(SUM(oi.sales), 2)       AS sales,
                   ROUND(SUM(oi.profit), 2)      AS profit,
                   COUNT(DISTINCT o.order_id)    AS orders
            FROM order_items oi
            JOIN orders  o ON o.order_id  = oi.order_id
            JOIN regions r ON r.region_id = o.region_id
            WHERE (:region IS NULL OR r.region_name = :region)
              AND (:state  IS NULL OR o.state = :state)
            GROUP BY o.city, o.state
            ORDER BY sales DESC
            LIMIT :limit
            """, nativeQuery = true)
    List<CitySales> findCitySales(@Param("region") String region,
                                  @Param("state") String state,
                                  @Param("limit") int limit);
}
