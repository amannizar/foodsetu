package com.aman.foodsetu.service;

import com.aman.foodsetu.dto.AuthResponse;
import com.aman.foodsetu.dto.LoginRequest;
import com.aman.foodsetu.dto.RegisterRequest;
import com.aman.foodsetu.dto.UserResponse;
import com.aman.foodsetu.entity.Role;
import com.aman.foodsetu.entity.User;
import com.aman.foodsetu.exception.BadRequestException;
import com.aman.foodsetu.exception.ConflictException;
import com.aman.foodsetu.exception.NotFoundException;
import com.aman.foodsetu.exception.UnauthorizedException;
import com.aman.foodsetu.repository.UserRepository;
import com.aman.foodsetu.util.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Registration, login and "who am I".
 *
 * Passwords are stored as BCrypt hashes. Login checks the typed password
 * against the hash and returns a JWT the frontend sends on every request.
 */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // Nobody can self-register as ADMIN; admins come from seed data only.
        if (request.role() == Role.ADMIN) {
            throw new BadRequestException("You can only register as DONOR or RECEIVER.");
        }
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("An account with this email already exists.");
        }

        // Donors can post immediately. Receivers must wait for admin
        // verification before they are allowed to claim food.
        boolean verified = request.role() == Role.DONOR;

        User user = new User(
                request.name().trim(),
                email,
                passwordEncoder.encode(request.password()),
                request.phone().trim(),
                request.role(),
                blankToNull(request.organisation()),
                blankToNull(request.area()),
                verified
        );
        userRepository.save(user);
        return AuthResponse.from(jwtUtil.generateToken(user), user);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();
        User user = userRepository.findByEmail(email)
                // Same message for unknown email and wrong password,
                // so attackers cannot probe which emails exist.
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password."));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid email or password.");
        }
        return AuthResponse.from(jwtUtil.generateToken(user), user);
    }

    @Transactional(readOnly = true)
    public UserResponse me(String email) {
        return UserResponse.from(getUserByEmail(email));
    }

    /** Shared helper: load the logged-in user or fail with 404. */
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User not found."));
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
