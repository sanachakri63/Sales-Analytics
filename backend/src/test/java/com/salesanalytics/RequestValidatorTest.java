package com.salesanalytics;

import com.salesanalytics.dto.KpiSummary;
import com.salesanalytics.exception.BadRequestException;
import com.salesanalytics.service.RequestValidator;
import com.salesanalytics.service.SortOptions;
import org.junit.jupiter.api.Test;
import org.springframework.data.projection.SpelAwareProxyProjectionFactory;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Fast unit tests (no database needed). Run with:  mvnw test
 */
class RequestValidatorTest {

    @Test
    void allowedSortKeyIsTranslatedToSqlColumn() {
        assertEquals("oi.sales", RequestValidator.resolveSortColumn("sales", SortOptions.ORDERS));
        assertEquals("o.order_date", RequestValidator.resolveSortColumn("orderDate", SortOptions.ORDERS));
    }

    @Test
    void sqlInjectionInSortByIsRejected() {
        assertThrows(BadRequestException.class,
                () -> RequestValidator.resolveSortColumn("sales; DROP TABLE orders", SortOptions.ORDERS));
    }

    @Test
    void directionMustBeAscOrDesc() {
        assertEquals("DESC", RequestValidator.resolveDirection("desc"));
        assertEquals("ASC", RequestValidator.resolveDirection("ASC"));
        assertThrows(BadRequestException.class, () -> RequestValidator.resolveDirection("sideways"));
    }

    @Test
    void pageAndSizeAreChecked() {
        assertDoesNotThrow(() -> RequestValidator.validatePage(0, 10));
        assertThrows(BadRequestException.class, () -> RequestValidator.validatePage(-1, 10));
        assertThrows(BadRequestException.class, () -> RequestValidator.validatePage(0, 500));
    }

    @Test
    void startDateAfterEndDateIsRejected() {
        assertThrows(BadRequestException.class, () -> RequestValidator.validateDateRange(
                LocalDate.of(2017, 12, 31), LocalDate.of(2017, 1, 1)));
    }

    /** Proves a Spring Data projection turns into the JSON Angular expects. */
    @Test
    void projectionSerializesToCamelCaseJson() throws Exception {
        Map<String, Object> row = new HashMap<>();
        row.put("totalRevenue", new BigDecimal("2297200.86"));
        row.put("totalProfit", new BigDecimal("286397.02"));
        row.put("totalOrders", 5009L);
        row.put("totalCustomers", 793L);
        row.put("totalProducts", 1894L);
        row.put("totalQuantity", 37873L);
        row.put("averageOrderValue", new BigDecimal("458.61"));

        KpiSummary kpis = new SpelAwareProxyProjectionFactory().createProjection(KpiSummary.class, row);
        String json = JsonMapper.builder().build().writeValueAsString(kpis);

        assertTrue(json.contains("\"totalRevenue\":2297200.86"), json);
        assertTrue(json.contains("\"totalOrders\":5009"), json);
        assertFalse(json.contains("target"), "proxy internals must not leak: " + json);
    }
}
