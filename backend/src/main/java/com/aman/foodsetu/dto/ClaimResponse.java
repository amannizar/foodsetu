package com.aman.foodsetu.dto;

import com.aman.foodsetu.entity.Claim;
import com.aman.foodsetu.entity.ClaimStatus;
import com.aman.foodsetu.entity.FoodListing;
import com.aman.foodsetu.entity.FoodType;

import java.time.LocalDateTime;

/**
 * Claim shape sent to the receiver.
 *
 * pickupCode is filled ONLY in the response to the claim request itself
 * (shown once). In every later response (GET /claims/mine) it is null,
 * because the server only stores the code's hash.
 *
 * donorPhone appears here because the receiver has claimed the food and
 * now legitimately needs to coordinate the pickup.
 */
public record ClaimResponse(
        Long id,
        Long listingId,
        String foodName,
        FoodType foodType,
        int servings,
        String pickupArea,
        String pickupAddress,
        String donorName,
        String donorOrganisation,
        String donorPhone,
        LocalDateTime expiresAt,
        ClaimStatus status,
        LocalDateTime claimedAt,
        LocalDateTime completedAt,
        String pickupCode
) {
    public static ClaimResponse from(Claim claim, String pickupCode) {
        FoodListing listing = claim.getListing();
        return new ClaimResponse(
                claim.getId(),
                listing.getId(),
                listing.getFoodName(),
                listing.getFoodType(),
                listing.getServings(),
                listing.getPickupArea(),
                listing.getPickupAddress(),
                listing.getDonor().getName(),
                listing.getDonor().getOrganisation(),
                listing.getDonor().getPhone(),
                listing.getExpiresAt(),
                claim.getStatus(),
                claim.getClaimedAt(),
                claim.getCompletedAt(),
                pickupCode
        );
    }
}
