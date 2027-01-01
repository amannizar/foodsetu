package com.aman.foodsetu.exception;

import org.springframework.http.HttpStatus;

/**
 * Base class for business-rule errors. Each subclass fixes the HTTP
 * status code, so services just throw the right exception and the
 * GlobalExceptionHandler turns it into { "error": ..., "status": ... }.
 */
public abstract class ApiException extends RuntimeException {

    private final HttpStatus status;

    protected ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
