package com.aman.foodsetu.service;

import com.aman.foodsetu.dto.ListingRequest;
import com.aman.foodsetu.dto.ListingResponse;
import com.aman.foodsetu.dto.PageResponse;
import com.aman.foodsetu.entity.Claim;
import com.aman.foodsetu.entity.ClaimStatus;
import com.aman.foodsetu.entity.FoodListing;
import com.aman.foodsetu.entity.FoodType;
import com.aman.foodsetu.entity.ListingStatus;
import com.aman.foodsetu.entity.User;
import com.aman.foodsetu.exception.BadRequestException;
import com.aman.foodsetu.exception.ConflictException;
import com.aman.foodsetu.exception.ForbiddenException;
import com.aman.foodsetu.exception.NotFoundException;
import com.aman.foodsetu.repository.ClaimRepository;
import com.aman.foodsetu.repository.FoodListingRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Listing rules: create, browse, edit, cancel.
 * Role checks (DONOR only) happen in SecurityConfig; ownership and
 * status checks happen here.
 */
@Service
public class ListingService {

    private final FoodListingRepository listingRepository;
    private final ClaimRepository claimRepository;
    private final AuthService authService;

    public ListingService(FoodListingRepository listingRepository,
                          ClaimRepository claimRepository,
                          AuthService authService) {
        this.listingRepository = listingRepository;
        this.claimRepository = claimRepository;
        this.authService = authService;
    }

    @Transactional
    public ListingResponse create(String donorEmail, ListingRequest request) {
        User donor = authService.getUserByEmail(donorEmail);
        validateTimes(request);

        FoodListing listing = new FoodListing();
        applyRequest(listing, request);
        listing.setDonor(donor);
        listing.setStatus(ListingStatus.AVAILABLE);
        listingRepository.save(listing);
        return ListingResponse.from(listing);
    }

    /**
     * Public browse: only AVAILABLE listings, soonest expiry first
     * (most urgent food on top), with optional filters and pagination.
     */
    @Transactional(readOnly = true)
    public PageResponse<ListingResponse> browse(String area, FoodType type,
                                                Integer minServings, int page, int size) {
        // Guard against silly page sizes from the client.
        int safeSize = Math.min(Math.max(size, 1), 50);
        int safePage = Math.max(page, 0);
        var pageable = PageRequest.of(safePage, safeSize,
                Sort.by(Sort.Direction.ASC, "expiresAt"));

        Page<FoodListing> result = listingRepository.browse(
                ListingStatus.AVAILABLE,
                blankToNull(area),
                type,
                minServings,
                pageable);
        return PageResponse.from(result.map(ListingResponse::from));
    }

    @Transactional(readOnly = true)
    public ListingResponse getById(Long id) {
        return ListingResponse.from(getListing(id));
    }

    @Transactional
    public ListingResponse update(String donorEmail, Long id, ListingRequest request) {
        FoodListing listing = getOwnedListing(donorEmail, id);
        if (listing.getStatus() != ListingStatus.AVAILABLE) {
            throw new ConflictException(
                    "Only an AVAILABLE listing can be edited. Current status: "
                            + listing.getStatus());
        }
        validateTimes(request);
        applyRequest(listing, request);
        listing.setUpdatedAt(LocalDateTime.now());
        listingRepository.save(listing);
        return ListingResponse.from(listing);
    }

    /**
     * Donor cancels their own unclaimed listing.
     * Soft delete: the row stays with status CANCELLED for history/stats.
     */
    @Transactional
    public ListingResponse cancel(String donorEmail, Long id) {
        FoodListing listing = getOwnedListing(donorEmail, id);
        if (listing.getStatus() != ListingStatus.AVAILABLE) {
            throw new ConflictException(
                    "Only an AVAILABLE listing can be cancelled. Current status: "
                            + listing.getStatus());
        }
        listing.setStatus(ListingStatus.CANCELLED);
        listing.setUpdatedAt(LocalDateTime.now());
        listingRepository.save(listing);
        return ListingResponse.from(listing);
    }

    /**
     * The donor's dashboard: all their listings, newest first.
     * For CLAIMED listings we attach the active claim id and the
     * receiver's organisation so the donor can verify the pickup code.
     */
    @Transactional(readOnly = true)
    public List<ListingResponse> myListings(String donorEmail) {
        User donor = authService.getUserByEmail(donorEmail);
        return listingRepository.findByDonorOrderByCreatedAtDesc(donor).stream()
                .map(listing -> {
                    if (listing.getStatus() == ListingStatus.CLAIMED) {
                        Claim active = claimRepository
                                .findFirstByListingAndStatus(listing, ClaimStatus.ACTIVE)
                                .orElse(null);
                        if (active != null) {
                            String org = active.getReceiver().getOrganisation();
                            if (org == null) {
                                org = active.getReceiver().getName();
                            }
                            return ListingResponse.from(listing, active.getId(), org);
                        }
                    }
                    return ListingResponse.from(listing);
                })
                .toList();
    }

    public FoodListing getListing(Long id) {
        return listingRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Listing not found."));
    }

    private FoodListing getOwnedListing(String donorEmail, Long id) {
        FoodListing listing = getListing(id);
        if (!listing.getDonor().getEmail().equals(donorEmail)) {
            throw new ForbiddenException("You can only manage your own listings.");
        }
        return listing;
    }

    /**
     * Time rules that Bean Validation cannot express on single fields:
     * prepared-at cannot be in the future, expiry must be after
     * prepared-at and still in the future.
     */
    private void validateTimes(ListingRequest request) {
        LocalDateTime now = LocalDateTime.now();
        if (request.preparedAt().isAfter(now)) {
            throw new BadRequestException("Prepared-at time cannot be in the future.");
        }
        if (!request.expiresAt().isAfter(request.preparedAt())) {
            throw new BadRequestException("Expiry time must be after the prepared-at time.");
        }
        if (!request.expiresAt().isAfter(now)) {
            throw new BadRequestException("Expiry time must be in the future.");
        }
    }

    private void applyRequest(FoodListing listing, ListingRequest request) {
        listing.setFoodName(request.foodName().trim());
        listing.setFoodType(request.foodType());
        listing.setServings(request.servings());
        listing.setPreparedAt(request.preparedAt());
        listing.setExpiresAt(request.expiresAt());
        listing.setPickupArea(request.pickupArea().trim());
        listing.setPickupAddress(request.pickupAddress().trim());
        listing.setNote(blankToNull(request.note()));
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
