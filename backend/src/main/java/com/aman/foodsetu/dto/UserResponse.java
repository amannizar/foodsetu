package com.aman.foodsetu.dto;

import com.aman.foodsetu.entity.Role;
import com.aman.foodsetu.entity.User;

/** Public profile shape. Never includes the password hash. */
public record UserResponse(
        Long id,
        String name,
        String email,
        String phone,
        Role role,
        String organisation,
        String area,
        boolean verified
) {
    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(),
                user.getPhone(), user.getRole(), user.getOrganisation(),
                user.getArea(), user.isVerified());
    }
}
