package com.aman.foodsetu.service;

import com.aman.foodsetu.dto.ClaimResponse;
import com.aman.foodsetu.entity.Claim;
import com.aman.foodsetu.entity.ClaimStatus;
import com.aman.foodsetu.entity.FoodListing;
import com.aman.foodsetu.entity.ListingStatus;
import com.aman.foodsetu.entity.Role;
import com.aman.foodsetu.entity.User;
import com.aman.foodsetu.exception.BadRequestException;
import com.aman.foodsetu.exception.ConflictException;
import com.aman.foodsetu.exception.ForbiddenException;
import com.aman.foodsetu.exception.NotFoundException;
import com.aman.foodsetu.repository.ClaimRepository;
import com.aman.foodsetu.repository.FoodListingRepository;
import com.aman.foodsetu.util.PickupCodeUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * The claim flow — the heart of FoodSetu.
 *
 *   claim:         verified receiver takes an AVAILABLE listing,
 *                  gets a 6-digit pickup code (shown once)
 *   verifyPickup:  donor types the code at handover -> PICKED_UP
 *   cancelClaim:   receiver releases the listing back to AVAILABLE
 */
@Service
public class ClaimService {

    /** Wrong pickup-code entries allowed before the claim locks. */
    static final int MAX_CODE_ATTEMPTS = 5;

    private final ClaimRepository claimRepository;
    private final FoodListingRepository listingRepository;
    private final AuthService authService;
    private final PickupCodeUtil pickupCodeUtil;

    public ClaimService(ClaimRepository claimRepository,
                        FoodListingRepository listingRepository,
                        AuthService authService,
                        PickupCodeUtil pickupCodeUtil) {
        this.claimRepository = claimRepository;
        this.listingRepository = listingRepository;
        this.authService = authService;
        this.pickupCodeUtil = pickupCodeUtil;
    }

    /**
     * Claim a listing. The whole method is one transaction: the status
     * change and the claim row succeed or fail together.
     *
     * Double-claim safety comes from claimIfAvailable(): a single atomic
     * UPDATE ... WHERE status = 'AVAILABLE'. Two receivers racing in the
     * same second -> one update changes 1 row (winner), the other changes
     * 0 rows and gets HTTP 409. A Java-side "if available then save"
     * check would let both through.
     */
    @Transactional
    public ClaimResponse claim(String receiverEmail, Long listingId) {
        User receiver = authService.getUserByEmail(receiverEmail);

        // Role is already enforced by SecurityConfig; the verified flag
        // is a business rule, so it is checked here.
        if (receiver.getRole() != Role.RECEIVER) {
            throw new ForbiddenException("Only receivers (NGOs) can claim food.");
        }
        if (!receiver.isVerified()) {
            throw new ForbiddenException(
                    "Your organisation is not verified yet. An admin must verify "
                            + "your account before you can claim food.");
        }

        FoodListing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new NotFoundException("Listing not found."));

        if (listing.getDonor().getId().equals(receiver.getId())) {
            throw new ConflictException("You cannot claim your own listing.");
        }
        if (!listing.getExpiresAt().isAfter(LocalDateTime.now())) {
            throw new ConflictException("This listing has already expired.");
        }

        int updated = listingRepository.claimIfAvailable(
                listingId, ListingStatus.CLAIMED, ListingStatus.AVAILABLE,
                LocalDateTime.now());
        if (updated == 0) {
            // Someone else claimed it first (or it was cancelled/expired).
            throw new ConflictException(
                    "This listing was just claimed by another organisation.");
        }
        listing.setStatus(ListingStatus.CLAIMED);

        String pickupCode = pickupCodeUtil.generateCode();
        Claim claim = new Claim();
        claim.setListing(listing);
        claim.setReceiver(receiver);
        claim.setPickupCodeHash(pickupCodeUtil.hash(pickupCode));
        claim.setStatus(ClaimStatus.ACTIVE);
        claimRepository.save(claim);

        // The plain code leaves the server only in this one response.
        return ClaimResponse.from(claim, pickupCode);
    }

    /**
     * Donor confirms handover by entering the receiver's pickup code.
     *
     * noRollbackFor: a wrong code must still save the incremented attempt
     * counter even though we throw an exception to report the error.
     */
    @Transactional(noRollbackFor = BadRequestException.class)
    public ClaimResponse verifyPickup(String donorEmail, Long claimId, String typedCode) {
        Claim claim = getClaim(claimId);
        FoodListing listing = claim.getListing();

        if (!listing.getDonor().getEmail().equals(donorEmail)) {
            throw new ForbiddenException("Only the donor of this listing can verify pickup.");
        }
        if (claim.getStatus() != ClaimStatus.ACTIVE
                || listing.getStatus() != ListingStatus.CLAIMED) {
            throw new ConflictException(
                    "This pickup cannot be verified. Claim status: " + claim.getStatus()
                            + ", listing status: " + listing.getStatus());
        }
        if (claim.getCodeAttempts() >= MAX_CODE_ATTEMPTS) {
            throw new ConflictException(
                    "Pickup code locked after " + MAX_CODE_ATTEMPTS
                            + " wrong attempts. Please contact the admin.");
        }

        if (!pickupCodeUtil.matches(typedCode, claim.getPickupCodeHash())) {
            claim.setCodeAttempts(claim.getCodeAttempts() + 1);
            claimRepository.save(claim);
            int remaining = MAX_CODE_ATTEMPTS - claim.getCodeAttempts();
            throw new BadRequestException(
                    "Incorrect pickup code. " + remaining + " attempt(s) remaining.");
        }

        claim.setStatus(ClaimStatus.COMPLETED);
        claim.setCompletedAt(LocalDateTime.now());
        claimRepository.save(claim);

        listing.setStatus(ListingStatus.PICKED_UP);
        listing.setUpdatedAt(LocalDateTime.now());
        listingRepository.save(listing);

        return ClaimResponse.from(claim, null);
    }

    /**
     * Receiver releases a claim they cannot fulfil. The listing goes back
     * to AVAILABLE for someone else — unless its expiry has already
     * passed, in which case it goes straight to EXPIRED.
     */
    @Transactional
    public ClaimResponse cancelClaim(String receiverEmail, Long claimId) {
        Claim claim = getClaim(claimId);
        if (!claim.getReceiver().getEmail().equals(receiverEmail)) {
            throw new ForbiddenException("You can only cancel your own claims.");
        }
        if (claim.getStatus() != ClaimStatus.ACTIVE) {
            throw new ConflictException(
                    "Only an active claim can be cancelled. Current status: "
                            + claim.getStatus());
        }

        claim.setStatus(ClaimStatus.CANCELLED);
        claimRepository.save(claim);

        FoodListing listing = claim.getListing();
        if (listing.getExpiresAt().isAfter(LocalDateTime.now())) {
            listing.setStatus(ListingStatus.AVAILABLE);
        } else {
            listing.setStatus(ListingStatus.EXPIRED);
        }
        listing.setUpdatedAt(LocalDateTime.now());
        listingRepository.save(listing);

        return ClaimResponse.from(claim, null);
    }

    /** The receiver's claims, newest first. Pickup codes are never re-shown. */
    @Transactional(readOnly = true)
    public List<ClaimResponse> myClaims(String receiverEmail) {
        User receiver = authService.getUserByEmail(receiverEmail);
        return claimRepository.findByReceiverOrderByClaimedAtDesc(receiver).stream()
                .map(claim -> ClaimResponse.from(claim, null))
                .toList();
    }

    private Claim getClaim(Long claimId) {
        return claimRepository.findById(claimId)
                .orElseThrow(() -> new NotFoundException("Claim not found."));
    }
}
