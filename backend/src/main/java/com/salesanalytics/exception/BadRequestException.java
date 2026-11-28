package com.salesanalytics.exception;

/** Thrown when a request parameter is invalid. Becomes HTTP 400 Bad Request. */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
