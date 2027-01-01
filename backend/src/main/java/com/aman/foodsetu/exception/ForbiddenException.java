package com.aman.foodsetu.exception;

import org.springframework.http.HttpStatus;

/** 403 - logged in, but not allowed (wrong role, unverified receiver, not the owner). */
public class ForbiddenException extends ApiException {
    public ForbiddenException(String message) {
        super(HttpStatus.FORBIDDEN, message);
    }
}
