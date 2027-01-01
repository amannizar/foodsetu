package com.aman.foodsetu.dto;

import com.aman.foodsetu.entity.Role;

/**
 * Personal impact numbers for the logged-in user.
 * Donor fields are 0 for receivers and vice versa; the frontend
 * shows the section matching the user's role.
 */
public record MyStatsResponse(
        Role role,
        boolean verified,
        long totalListingsPosted,
        long totalServingsDonated,
        long totalClaims,
        long totalServingsReceived
) {
}
