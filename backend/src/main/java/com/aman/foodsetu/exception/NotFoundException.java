package com.aman.foodsetu.exception;

import org.springframework.http.HttpStatus;

/** 404 - the requested listing / claim / user does not exist. */
public class NotFoundException extends ApiException {
    public NotFoundException(String message) {
        super(HttpStatus.NOT_FOUND, message);
    }
}
