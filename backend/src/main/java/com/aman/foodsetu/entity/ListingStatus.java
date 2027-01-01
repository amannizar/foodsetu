package com.aman.foodsetu.entity;

/**
 * Lifecycle of a food listing:
 *
 *   AVAILABLE --claim--> CLAIMED --pickup code verified--> PICKED_UP
 *   AVAILABLE --donor cancels--> CANCELLED
 *   CLAIMED   --receiver cancels--> AVAILABLE (or EXPIRED if past expiry)
 *   AVAILABLE / CLAIMED --expiry passes (scheduler)--> EXPIRED
 */
public enum ListingStatus {
    AVAILABLE,
    CLAIMED,
    PICKED_UP,
    EXPIRED,
    CANCELLED
}
