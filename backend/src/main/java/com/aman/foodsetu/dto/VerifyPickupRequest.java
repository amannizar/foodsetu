package com.aman.foodsetu.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/** The 6-digit code the receiver shows the donor at pickup. */
public record VerifyPickupRequest(
        @NotBlank(message = "pickup code is required")
        @Pattern(regexp = "\\d{6}", message = "pickup code must be exactly 6 digits")
        String code
) {
}
