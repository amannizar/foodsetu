package com.aman.foodsetu.dto;

import com.aman.foodsetu.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Sign-up form data. Role must be DONOR or RECEIVER;
 * ADMIN accounts are only created by seed data, never via the API.
 */
public record RegisterRequest(
        @NotBlank(message = "name is required")
        @Size(max = 100, message = "name must be at most 100 characters")
        String name,

        @NotBlank(message = "email is required")
        @Email(message = "email must be a valid email address")
        @Size(max = 150, message = "email must be at most 150 characters")
        String email,

        @NotBlank(message = "password is required")
        @Size(min = 6, max = 72, message = "password must be 6 to 72 characters")
        String password,

        @NotBlank(message = "phone is required")
        @Size(min = 10, max = 15, message = "phone must be 10 to 15 characters")
        String phone,

        @NotNull(message = "role is required (DONOR or RECEIVER)")
        Role role,

        @Size(max = 150, message = "organisation must be at most 150 characters")
        String organisation,

        @Size(max = 80, message = "area must be at most 80 characters")
        String area
) {
}
