package com.salesanalytics.repository;

import com.salesanalytics.dto.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Paginated, searchable, sortable lists: orders, products, customers.
 *
 * The WHERE and ORDER BY parts change with every request, so the SQL is
 * assembled here at runtime:
 *   - user VALUES (search text, region, dates) are always bound as
 *     :parameters, never glued into the SQL string -> no SQL injection;
 *   - the ORDER BY column arrives already validated against an allow-list
 *     in the service layer (see SortOptions).
 */
@Repository
public class ListingRepository {

    @PersistenceContext
    private EntityManager entityManager;

    // ------------------------------------------------------------------ orders

    private static final String ORDER_FROM = """
             FROM order_items oi
             JOIN orders     o   ON o.order_id      = oi.order_id
             JOIN customers  c   ON c.customer_id   = o.customer_id
             JOIN regions    r   ON r.region_id     = o.region_id
             JOIN products   p   ON p.product_key   = oi.product_key
             JOIN categories cat ON cat.category_id = p.category_id
            """;

    public PageResponse<OrderRow> findOrders(OrderFilter filter, String orderByColumn,
                                             String direction, int page, int size) {
        StringBuilder where = new StringBuilder(" WHERE 1 = 1");
        Map<String, Object> params = new LinkedHashMap<>();

        if (hasText(filter.orderId())) {
            where.append(" AND o.order_id LIKE :orderId");
            params.put("orderId", contains(filter.orderId()));
        }
        if (hasText(filter.customerName())) {
            where.append(" AND c.customer_name LIKE :customerName");
            params.put("customerName", contains(filter.customerName()));
        }
        if (hasText(filter.region())) {
            where.append(" AND r.region_name = :region");
            params.put("region", filter.region().trim());
        }
        if (hasText(filter.category())) {
            where.append(" AND cat.category_name = :category");
            params.put("category", filter.category().trim());
        }
        if (filter.startDate() != null) {
            where.append(" AND o.order_date >= :startDate");
            params.put("startDate", filter.startDate());
        }
        if (filter.endDate() != null) {
            where.append(" AND o.order_date <= :endDate");
            params.put("endDate", filter.endDate());
        }

        String sql = """
                SELECT oi.row_id, o.order_id, o.order_date, o.ship_date,
                       c.customer_name, c.segment, r.region_name,
                       p.product_name, cat.category_name,
                       oi.sales, oi.quantity, oi.discount, oi.profit
                """ + ORDER_FROM + where
                + " ORDER BY " + orderByColumn + " " + direction + ", oi.row_id ASC"
                + " LIMIT :limit OFFSET :offset";

        List<Object[]> rows = runPage(sql, params, page, size);
        List<OrderRow> content = rows.stream().map(r -> new OrderRow(
                toInt(r[0]), (String) r[1], toDate(r[2]), toDate(r[3]),
                (String) r[4], (String) r[5], (String) r[6],
                (String) r[7], (String) r[8],
                toDecimal(r[9]), toInt(r[10]), toDecimal(r[11]), toDecimal(r[12])
        )).toList();

        long total = count("SELECT COUNT(*)" + ORDER_FROM + where, params);
        return PageResponse.of(content, page, size, total);
    }

    // ---------------------------------------------------------------- products

    public PageResponse<ProductRow> findProducts(String search, String category, String subCategory,
                                                 String orderByColumn, String direction,
                                                 int page, int size) {
        StringBuilder where = new StringBuilder(" WHERE 1 = 1");
        Map<String, Object> params = new LinkedHashMap<>();

        if (hasText(search)) {
            where.append(" AND (p.product_name LIKE :search OR p.product_id LIKE :search)");
            params.put("search", contains(search));
        }
        if (hasText(category)) {
            where.append(" AND cat.category_name = :category");
            params.put("category", category.trim());
        }
        if (hasText(subCategory)) {
            where.append(" AND cat.sub_category = :subCategory");
            params.put("subCategory", subCategory.trim());
        }

        String from = """
                 FROM products p
                 JOIN categories  cat ON cat.category_id = p.category_id
                 JOIN order_items oi  ON oi.product_key  = p.product_key
                """;

        String sql = """
                SELECT p.product_id, p.product_name, cat.category_name, cat.sub_category,
                       ROUND(SUM(oi.sales), 2)      AS revenue,
                       ROUND(SUM(oi.profit), 2)     AS profit,
                       SUM(oi.quantity)             AS units_sold,
                       COUNT(DISTINCT oi.order_id)  AS order_count
                """ + from + where
                + " GROUP BY p.product_key, p.product_id, p.product_name, cat.category_name, cat.sub_category"
                + " ORDER BY " + orderByColumn + " " + direction + ", p.product_key ASC"
                + " LIMIT :limit OFFSET :offset";

        List<ProductRow> content = runPage(sql, params, page, size).stream().map(r -> new ProductRow(
                (String) r[0], (String) r[1], (String) r[2], (String) r[3],
                toDecimal(r[4]), toDecimal(r[5]), toLong(r[6]), toLong(r[7])
        )).toList();

        long total = count("""
                SELECT COUNT(*) FROM products p
                JOIN categories cat ON cat.category_id = p.category_id
                """ + where, params);
        return PageResponse.of(content, page, size, total);
    }

    // --------------------------------------------------------------- customers

    public PageResponse<CustomerRow> findCustomers(String search, String segment,
                                                   String orderByColumn, String direction,
                                                   int page, int size) {
        StringBuilder where = new StringBuilder(" WHERE 1 = 1");
        Map<String, Object> params = new LinkedHashMap<>();

        if (hasText(search)) {
            where.append(" AND (c.customer_name LIKE :search OR c.customer_id LIKE :search)");
            params.put("search", contains(search));
        }
        if (hasText(segment)) {
            where.append(" AND c.segment = :segment");
            params.put("segment", segment.trim());
        }

        String sql = """
                SELECT c.customer_id, c.customer_name, c.segment,
                       ROUND(SUM(oi.sales), 2)      AS revenue,
                       ROUND(SUM(oi.profit), 2)     AS profit,
                       COUNT(DISTINCT o.order_id)   AS order_count,
                       SUM(oi.quantity)             AS units_sold
                FROM customers c
                JOIN orders      o  ON o.customer_id = c.customer_id
                JOIN order_items oi ON oi.order_id   = o.order_id
                """ + where
                + " GROUP BY c.customer_id, c.customer_name, c.segment"
                + " ORDER BY " + orderByColumn + " " + direction + ", c.customer_id ASC"
                + " LIMIT :limit OFFSET :offset";

        List<CustomerRow> content = runPage(sql, params, page, size).stream().map(r -> new CustomerRow(
                (String) r[0], (String) r[1], (String) r[2],
                toDecimal(r[3]), toDecimal(r[4]), toLong(r[5]), toLong(r[6])
        )).toList();

        long total = count("SELECT COUNT(*) FROM customers c" + where, params);
        return PageResponse.of(content, page, size, total);
    }

    // ----------------------------------------------------------------- helpers

    @SuppressWarnings("unchecked")
    private List<Object[]> runPage(String sql, Map<String, Object> params, int page, int size) {
        Query query = entityManager.createNativeQuery(sql);
        params.forEach(query::setParameter);
        query.setParameter("limit", size);
        query.setParameter("offset", page * size);      // OFFSET = page number x page size
        return query.getResultList();
    }

    private long count(String sql, Map<String, Object> params) {
        Query query = entityManager.createNativeQuery(sql);
        params.forEach(query::setParameter);
        return toLong(query.getSingleResult());
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    /** "abc" -> "%abc%", with LIKE wildcards typed by the user escaped. */
    private static String contains(String value) {
        String escaped = value.trim()
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
        return "%" + escaped + "%";
    }

    private static Integer toInt(Object v) {
        return v == null ? null : ((Number) v).intValue();
    }

    private static Long toLong(Object v) {
        return v == null ? null : ((Number) v).longValue();
    }

    private static BigDecimal toDecimal(Object v) {
        if (v == null) return null;
        if (v instanceof BigDecimal b) return b;
        return new BigDecimal(v.toString());
    }

    private static LocalDate toDate(Object v) {
        if (v == null) return null;
        if (v instanceof LocalDate d) return d;
        if (v instanceof java.sql.Date d) return d.toLocalDate();
        if (v instanceof LocalDateTime dt) return dt.toLocalDate();
        if (v instanceof java.util.Date d) return new java.sql.Date(d.getTime()).toLocalDate();
        return LocalDate.parse(v.toString());
    }
}
