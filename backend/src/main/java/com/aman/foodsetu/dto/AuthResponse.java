package com.aman.foodsetu.dto;

import com.aman.foodsetu.entity.Role;
import com.aman.foodsetu.entity.User;

/** Returned after register/login: the JWT plus basic profile info for the UI. */
public record AuthResponse(
        String token,
        Long id,
        String name,
        String email,
        Role role,
        boolean verified,
        String organisation,
        String area
) {
    public static AuthResponse from(String token, User user) {
        return new AuthResponse(token, user.getId(), user.getName(), user.getEmail(),
                user.getRole(), user.isVerified(), user.getOrganisation(), user.getArea());
    }
}
