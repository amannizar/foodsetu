package com.aman.foodsetu.dto;

import com.aman.foodsetu.entity.FoodType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/**
 * Create/edit listing form data.
 * Time rules (expiry after prepared-at, expiry in the future) are checked
 * in ListingService because they compare two fields with each other.
 */
public record ListingRequest(
        @NotBlank(message = "food name is required")
        @Size(max = 150, message = "food name must be at most 150 characters")
        String foodName,

        @NotNull(message = "food type is required (VEG, NON_VEG or EGG)")
        FoodType foodType,

        @Min(value = 1, message = "servings must be at least 1")
        @Max(value = 5000, message = "servings must be at most 5000")
        int servings,

        @NotNull(message = "prepared-at time is required")
        LocalDateTime preparedAt,

        @NotNull(message = "expiry time is required")
        LocalDateTime expiresAt,

        @NotBlank(message = "pickup area is required")
        @Size(max = 80, message = "pickup area must be at most 80 characters")
        String pickupArea,

        @NotBlank(message = "pickup address is required")
        @Size(max = 255, message = "pickup address must be at most 255 characters")
        String pickupAddress,

        @Size(max = 255, message = "note must be at most 255 characters")
        String note
) {
}
