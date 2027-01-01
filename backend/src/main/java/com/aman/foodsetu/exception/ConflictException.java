package com.aman.foodsetu.exception;

import org.springframework.http.HttpStatus;

/**
 * 409 - the request is valid but conflicts with the current state:
 * already claimed, expired, or an invalid status transition.
 */
public class ConflictException extends ApiException {
    public ConflictException(String message) {
        super(HttpStatus.CONFLICT, message);
    }
}
