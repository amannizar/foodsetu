package com.aman.foodsetu.dto;

/** Platform-wide impact numbers shown on the home page. */
public record PublicStatsResponse(
        long totalServingsRescued,
        long totalPickupsCompleted,
        long totalListings,
        long activeListings,
        long totalDonors,
        long totalReceivers
) {
}
