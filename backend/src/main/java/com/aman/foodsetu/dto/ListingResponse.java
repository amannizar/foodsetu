package com.aman.foodsetu.dto;

import com.aman.foodsetu.entity.FoodListing;
import com.aman.foodsetu.entity.FoodType;
import com.aman.foodsetu.entity.ListingStatus;

import java.time.LocalDateTime;

/**
 * Listing shape sent to the frontend.
 *
 * Privacy rule: there is deliberately NO donor phone field here.
 * The phone is revealed only inside ClaimResponse, after a receiver
 * has successfully claimed the listing.
 *
 * activeClaimId / claimedByOrganisation are only filled on the donor's
 * own dashboard (GET /listings/mine) so the donor can verify the pickup
 * code; they are null in public browse/detail responses.
 */
public record ListingResponse(
        Long id,
        String foodName,
        FoodType foodType,
        int servings,
        LocalDateTime preparedAt,
        LocalDateTime expiresAt,
        String pickupArea,
        String pickupAddress,
        String note,
        ListingStatus status,
        String donorName,
        String donorOrganisation,
        LocalDateTime createdAt,
        Long activeClaimId,
        String claimedByOrganisation
) {
    public static ListingResponse from(FoodListing listing) {
        return from(listing, null, null);
    }

    public static ListingResponse from(FoodListing listing,
                                       Long activeClaimId,
                                       String claimedByOrganisation) {
        return new ListingResponse(
                listing.getId(),
                listing.getFoodName(),
                listing.getFoodType(),
                listing.getServings(),
                listing.getPreparedAt(),
                listing.getExpiresAt(),
                listing.getPickupArea(),
                listing.getPickupAddress(),
                listing.getNote(),
                listing.getStatus(),
                listing.getDonor().getName(),
                listing.getDonor().getOrganisation(),
                listing.getCreatedAt(),
                activeClaimId,
                claimedByOrganisation
        );
    }
}
