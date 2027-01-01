package com.aman.foodsetu.entity;

/** Who a user is on the platform. */
public enum Role {
    DONOR,      // hotel / hostel / PG / caterer with surplus food
    RECEIVER,   // NGO / community kitchen that collects food
    ADMIN       // platform owner; verifies receivers
}
