package com.salesanalytics.exception;

import java.time.LocalDateTime;

/**
 * The JSON body returned for every error, for example:
 * { "timestamp": "...", "status": 400, "error": "Bad Request",
 *   "message": "sortBy must be one of [orderDate, sales, profit]", "path": "/api/orders" }
 */
public record ErrorResponse(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        String path) {
}
