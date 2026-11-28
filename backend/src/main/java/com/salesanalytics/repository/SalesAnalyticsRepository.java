package com.salesanalytics.repository;

import com.salesanalytics.dto.DateRangeSummary;
import com.salesanalytics.dto.PeriodSales;
import com.salesanalytics.entity.OrderItem;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

/**
 * SQL for the Sales Analytics page.
 *
 * Every period query has the same shape:
 *   inner query -> GROUP BY the period and SUM the money
 *   outer query -> LAG() reads the PREVIOUS period's sales, so MySQL itself
 *                  computes growth % = (this - previous) / previous * 100
 */
public interface SalesAnalyticsRepository extends Repository<OrderItem, Integer> {

    String GROWTH_SELECT = """
            SELECT t.period                            AS period,
                   t.sales                             AS sales,
                   t.profit                            AS profit,
                   t.orders                            AS orders,
                   ROUND(t.profit / t.sales * 100, 2)  AS profitMargin,
                   ROUND((t.sales - LAG(t.sales) OVER (ORDER BY t.period))
                         / LAG(t.sales) OVER (ORDER BY t.period) * 100, 2) AS growthPercent
            FROM (
            """;

    String TOTALS = """
                   ROUND(SUM(oi.sales), 2)     AS sales,
                   ROUND(SUM(oi.profit), 2)    AS profit,
                   COUNT(DISTINCT o.order_id)  AS orders
            FROM order_items oi
            JOIN orders o ON o.order_id = oi.order_id
            """;

    @Query(value = GROWTH_SELECT
            + " SELECT DATE_FORMAT(o.order_date, '%Y-%m-%d') AS period, " + TOTALS
            + " WHERE o.order_date BETWEEN :startDate AND :endDate"
            + " GROUP BY period ) t ORDER BY t.period", nativeQuery = true)
    List<PeriodSales> findDaily(@Param("startDate") LocalDate startDate,
                                @Param("endDate") LocalDate endDate);

    @Query(value = GROWTH_SELECT
            + " SELECT DATE_FORMAT(o.order_date, '%Y-%m') AS period, " + TOTALS
            + " GROUP BY period ) t ORDER BY t.period", nativeQuery = true)
    List<PeriodSales> findMonthly();

    @Query(value = GROWTH_SELECT
            + " SELECT CONCAT(YEAR(o.order_date), '-Q', QUARTER(o.order_date)) AS period, " + TOTALS
            + " GROUP BY period ) t ORDER BY t.period", nativeQuery = true)
    List<PeriodSales> findQuarterly();

    @Query(value = GROWTH_SELECT
            + " SELECT CAST(YEAR(o.order_date) AS CHAR) AS period, " + TOTALS
            + " GROUP BY period ) t ORDER BY t.period", nativeQuery = true)
    List<PeriodSales> findYearly();

    /** "Sales between two dates": one row of totals. */
    @Query(value = """
            SELECT ROUND(COALESCE(SUM(oi.sales), 0), 2)       AS sales,
                   ROUND(COALESCE(SUM(oi.profit), 0), 2)      AS profit,
                   COUNT(DISTINCT o.order_id)                 AS orders,
                   COALESCE(SUM(oi.quantity), 0)              AS quantity,
                   ROUND(COALESCE(SUM(oi.sales) / NULLIF(COUNT(DISTINCT o.order_id), 0), 0), 2)
                                                              AS averageOrderValue
            FROM order_items oi
            JOIN orders o ON o.order_id = oi.order_id
            WHERE o.order_date BETWEEN :startDate AND :endDate
            """, nativeQuery = true)
    DateRangeSummary findRangeSummary(@Param("startDate") LocalDate startDate,
                                      @Param("endDate") LocalDate endDate);
}
