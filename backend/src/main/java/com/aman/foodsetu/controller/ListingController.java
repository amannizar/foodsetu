package com.aman.foodsetu.controller;

import com.aman.foodsetu.dto.ClaimResponse;
import com.aman.foodsetu.dto.ListingRequest;
import com.aman.foodsetu.dto.ListingResponse;
import com.aman.foodsetu.dto.PageResponse;
import com.aman.foodsetu.entity.FoodType;
import com.aman.foodsetu.service.ClaimService;
import com.aman.foodsetu.service.ListingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Listing endpoints, plus claiming a listing (POST /listings/{id}/claim). */
@RestController
@RequestMapping("/api/v1/listings")
public class ListingController {

    private final ListingService listingService;
    private final ClaimService claimService;

    public ListingController(ListingService listingService, ClaimService claimService) {
        this.listingService = listingService;
        this.claimService = claimService;
    }

    @PostMapping
    public ResponseEntity<ListingResponse> create(Authentication authentication,
                                                  @Valid @RequestBody ListingRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(listingService.create(authentication.getName(), request));
    }

    /** Public browse with optional filters: ?area=Hebbal&type=VEG&minServings=20&page=0&size=12 */
    @GetMapping
    public ResponseEntity<PageResponse<ListingResponse>> browse(
            @RequestParam(required = false) String area,
            @RequestParam(required = false) FoodType type,
            @RequestParam(required = false) Integer minServings,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        return ResponseEntity.ok(
                listingService.browse(area, type, minServings, page, size));
    }

    @GetMapping("/mine")
    public ResponseEntity<List<ListingResponse>> myListings(Authentication authentication) {
        return ResponseEntity.ok(listingService.myListings(authentication.getName()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ListingResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(listingService.getById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ListingResponse> update(Authentication authentication,
                                                  @PathVariable Long id,
                                                  @Valid @RequestBody ListingRequest request) {
        return ResponseEntity.ok(
                listingService.update(authentication.getName(), id, request));
    }

    /** Soft cancel: status becomes CANCELLED, the row is kept. */
    @DeleteMapping("/{id}")
    public ResponseEntity<ListingResponse> cancel(Authentication authentication,
                                                  @PathVariable Long id) {
        return ResponseEntity.ok(listingService.cancel(authentication.getName(), id));
    }

    /** Verified receivers only; returns the pickup code exactly once. */
    @PostMapping("/{id}/claim")
    public ResponseEntity<ClaimResponse> claim(Authentication authentication,
                                               @PathVariable Long id) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(claimService.claim(authentication.getName(), id));
    }
}
