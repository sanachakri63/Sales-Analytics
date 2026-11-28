package com.salesanalytics.service;

import com.salesanalytics.exception.BadRequestException;

import java.time.LocalDate;
import java.util.Map;

/**
 * Small helper methods that check request parameters before any SQL runs.
 * Every failure throws BadRequestException -> HTTP 400 with a clear message.
 */
public final class RequestValidator {

    public static final int MAX_PAGE_SIZE = 100;
    public static final int MAX_LIMIT = 50;

    private RequestValidator() { }

    public static void validatePage(int page, int size) {
        if (page < 0) {
            throw new BadRequestException("page must be 0 or greater");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new BadRequestException("size must be between 1 and " + MAX_PAGE_SIZE);
        }
    }

    public static void validateLimit(int limit) {
        if (limit < 1 || limit > MAX_LIMIT) {
            throw new BadRequestException("limit must be between 1 and " + MAX_LIMIT);
        }
    }

    public static void validateDateRange(LocalDate start, LocalDate end) {
        if (start != null && end != null && start.isAfter(end)) {
            throw new BadRequestException("startDate must be on or before endDate");
        }
    }

    /**
     * SQL INJECTION PROTECTION for ORDER BY.
     * Column names cannot be sent as :parameters, so instead we only accept
     * keys from a fixed allow-list and translate them to real SQL columns.
     * "sales; DROP TABLE orders" is not in the map -> 400, nothing runs.
     */
    public static String resolveSortColumn(String sortBy, Map<String, String> allowed) {
        String column = allowed.get(sortBy);
        if (column == null) {
            throw new BadRequestException("sortBy must be one of " + allowed.keySet());
        }
        return column;
    }

    /** Only "asc" or "desc" (any case) are accepted; returns ASC / DESC. */
    public static String resolveDirection(String direction) {
        if ("asc".equalsIgnoreCase(direction)) return "ASC";
        if ("desc".equalsIgnoreCase(direction)) return "DESC";
        throw new BadRequestException("direction must be 'asc' or 'desc'");
    }

    /** Turns "" into null so optional filters are ignored. */
    public static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
