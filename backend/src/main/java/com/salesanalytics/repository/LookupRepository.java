package com.salesanalytics.repository;

import com.salesanalytics.dto.CategoryOption;
import com.salesanalytics.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

/**
 * Values for the filter dropdowns (regions, categories, segments, date limits).
 *
 * These queries are JPQL, not native SQL: they use ENTITY and FIELD names
 * (Region.regionName) instead of table and column names (regions.region_name).
 * Hibernate translates them to MySQL for us.
 */
public interface LookupRepository extends JpaRepository<Category, Integer> {

    @Query("SELECT r.regionName FROM Region r ORDER BY r.regionName")
    List<String> findRegionNames();

    @Query("SELECT DISTINCT c.categoryName FROM Category c ORDER BY c.categoryName")
    List<String> findCategoryNames();

    /** JPQL "constructor expression": builds one CategoryOption record per row. */
    @Query("""
            SELECT new com.salesanalytics.dto.CategoryOption(c.categoryName, c.subCategory)
            FROM Category c
            ORDER BY c.categoryName, c.subCategory
            """)
    List<CategoryOption> findCategoryOptions();

    @Query("SELECT DISTINCT cu.segment FROM Customer cu ORDER BY cu.segment")
    List<String> findSegments();

    @Query("SELECT MIN(o.orderDate) FROM SalesOrder o")
    LocalDate findMinOrderDate();

    @Query("SELECT MAX(o.orderDate) FROM SalesOrder o")
    LocalDate findMaxOrderDate();
}
