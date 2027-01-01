package com.aman.foodsetu.controller;

import com.aman.foodsetu.dto.ClaimResponse;
import com.aman.foodsetu.dto.VerifyPickupRequest;
import com.aman.foodsetu.service.ClaimService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Claim endpoints after the initial claim (which lives under /listings). */
@RestController
@RequestMapping("/api/v1/claims")
public class ClaimController {

    private final ClaimService claimService;

    public ClaimController(ClaimService claimService) {
        this.claimService = claimService;
    }

    /** Donor enters the receiver's 6-digit code to complete the handover. */
    @PostMapping("/{id}/verify-pickup")
    public ResponseEntity<ClaimResponse> verifyPickup(Authentication authentication,
                                                      @PathVariable Long id,
                                                      @Valid @RequestBody VerifyPickupRequest request) {
        return ResponseEntity.ok(claimService.verifyPickup(
                authentication.getName(), id, request.code()));
    }

    /** Receiver releases a claim they cannot fulfil. */
    @PostMapping("/{id}/cancel")
    public ResponseEntity<ClaimResponse> cancel(Authentication authentication,
                                                @PathVariable Long id) {
        return ResponseEntity.ok(
                claimService.cancelClaim(authentication.getName(), id));
    }

    @GetMapping("/mine")
    public ResponseEntity<List<ClaimResponse>> myClaims(Authentication authentication) {
        return ResponseEntity.ok(claimService.myClaims(authentication.getName()));
    }
}
