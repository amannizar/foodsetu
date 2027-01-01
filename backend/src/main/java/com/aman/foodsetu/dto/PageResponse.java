package com.aman.foodsetu.dto;

import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Simple pagination wrapper. We map Spring's Page into this shape so the
 * API response stays stable and easy for the frontend to consume.
 */
public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
    public static <T> PageResponse<T> from(Page<T> page) {
        return new PageResponse<>(page.getContent(), page.getNumber(),
                page.getSize(), page.getTotalElements(), page.getTotalPages());
    }
}
