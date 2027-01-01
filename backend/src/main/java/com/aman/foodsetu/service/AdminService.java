package com.aman.foodsetu.service;

import com.aman.foodsetu.dto.UserResponse;
import com.aman.foodsetu.entity.Role;
import com.aman.foodsetu.entity.User;
import com.aman.foodsetu.exception.BadRequestException;
import com.aman.foodsetu.exception.NotFoundException;
import com.aman.foodsetu.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Admin actions. Only receiver verification in v1 — the trust gate that
 * stops random accounts from claiming food meant for real NGOs.
 * (Admin role itself is enforced in SecurityConfig.)
 */
@Service
public class AdminService {

    private final UserRepository userRepository;

    public AdminService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<UserResponse> pendingReceivers() {
        return userRepository
                .findByRoleAndVerifiedFalseOrderByCreatedAtAsc(Role.RECEIVER)
                .stream()
                .map(UserResponse::from)
                .toList();
    }

    @Transactional
    public UserResponse verifyReceiver(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found."));
        if (user.getRole() != Role.RECEIVER) {
            throw new BadRequestException("Only receiver accounts need verification.");
        }
        user.setVerified(true);
        userRepository.save(user);
        return UserResponse.from(user);
    }
}
