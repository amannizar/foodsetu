package com.aman.foodsetu.exception;

import org.springframework.http.HttpStatus;

/** 400 - the request itself is invalid (e.g. expiry before prepared-at). */
public class BadRequestException extends ApiException {
    public BadRequestException(String message) {
        super(HttpStatus.BAD_REQUEST, message);
    }
}
