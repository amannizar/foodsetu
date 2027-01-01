package com.aman.foodsetu.controller;

import com.aman.foodsetu.dto.UserResponse;
import com.aman.foodsetu.service.AdminService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Admin endpoints (ADMIN role enforced in SecurityConfig). */
@RestController
@RequestMapping("/api/v1/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/receivers/pending")
    public ResponseEntity<List<UserResponse>> pendingReceivers() {
        return ResponseEntity.ok(adminService.pendingReceivers());
    }

    @PostMapping("/receivers/{id}/verify")
    public ResponseEntity<UserResponse> verifyReceiver(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.verifyReceiver(id));
    }
}
