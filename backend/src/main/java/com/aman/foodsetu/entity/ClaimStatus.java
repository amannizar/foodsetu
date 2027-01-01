package com.aman.foodsetu.entity;

/** Lifecycle of one receiver's claim on a listing. */
public enum ClaimStatus {
    ACTIVE,     // claimed, waiting for pickup
    COMPLETED,  // pickup code verified, food handed over
    CANCELLED,  // receiver released the claim
    EXPIRED     // listing expired before pickup happened
}
