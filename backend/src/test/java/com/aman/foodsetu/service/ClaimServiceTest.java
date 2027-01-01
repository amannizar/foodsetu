package com.aman.foodsetu.service;

import com.aman.foodsetu.dto.ClaimResponse;
import com.aman.foodsetu.entity.Claim;
import com.aman.foodsetu.entity.ClaimStatus;
import com.aman.foodsetu.entity.FoodListing;
import com.aman.foodsetu.entity.FoodType;
import com.aman.foodsetu.entity.ListingStatus;
import com.aman.foodsetu.entity.Role;
import com.aman.foodsetu.entity.User;
import com.aman.foodsetu.exception.BadRequestException;
import com.aman.foodsetu.exception.ConflictException;
import com.aman.foodsetu.exception.ForbiddenException;
import com.aman.foodsetu.repository.ClaimRepository;
import com.aman.foodsetu.repository.FoodListingRepository;
import com.aman.foodsetu.util.PickupCodeUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for the claim rules. Repositories are mocked, so no
 * database or Spring context is needed: these test the business logic
 * only, and run in milliseconds.
 */
@ExtendWith(MockitoExtension.class)
class ClaimServiceTest {

    @Mock
    private ClaimRepository claimRepository;
    @Mock
    private FoodListingRepository listingRepository;
    @Mock
    private AuthService authService;
    @Mock
    private PickupCodeUtil pickupCodeUtil;

    @InjectMocks
    private ClaimService claimService;

    private User donor;
    private User verifiedReceiver;
    private FoodListing listing;

    @BeforeEach
    void setUp() {
        donor = new User("Ramesh", "donor@demo.com", "hash", "9000000002",
                Role.DONOR, "Sunrise Hostel", "Hebbal", true);
        donor.setId(1L);

        verifiedReceiver = new User("Annapurna", "ngo@demo.com", "hash", "9000000005",
                Role.RECEIVER, "Annapurna Trust", "Hebbal", true);
        verifiedReceiver.setId(2L);

        listing = new FoodListing();
        listing.setId(10L);
        listing.setDonor(donor);
        listing.setFoodName("Veg Biryani");
        listing.setFoodType(FoodType.VEG);
        listing.setServings(60);
        listing.setPreparedAt(LocalDateTime.now().minusHours(1));
        listing.setExpiresAt(LocalDateTime.now().plusHours(2));
        listing.setPickupArea("Hebbal");
        listing.setPickupAddress("Sunrise Hostel, Hebbal");
        listing.setStatus(ListingStatus.AVAILABLE);
    }

    @Test
    void claim_succeeds_forVerifiedReceiver_andReturnsPickupCode() {
        when(authService.getUserByEmail("ngo@demo.com")).thenReturn(verifiedReceiver);
        when(listingRepository.findById(10L)).thenReturn(Optional.of(listing));
        // Atomic update changed 1 row -> this receiver won the claim.
        when(listingRepository.claimIfAvailable(eq(10L), eq(ListingStatus.CLAIMED),
                eq(ListingStatus.AVAILABLE), any())).thenReturn(1);
        when(pickupCodeUtil.generateCode()).thenReturn("482910");
        when(pickupCodeUtil.hash("482910")).thenReturn("hashed-code");
        when(claimRepository.save(any(Claim.class))).thenAnswer(inv -> inv.getArgument(0));

        ClaimResponse response = claimService.claim("ngo@demo.com", 10L);

        assertEquals("482910", response.pickupCode());
        assertEquals(ClaimStatus.ACTIVE, response.status());
        assertEquals("9000000002", response.donorPhone()); // revealed after claim
        verify(claimRepository).save(any(Claim.class));
    }

    @Test
    void claim_throws409_whenAnotherReceiverClaimedFirst() {
        when(authService.getUserByEmail("ngo@demo.com")).thenReturn(verifiedReceiver);
        when(listingRepository.findById(10L)).thenReturn(Optional.of(listing));
        // Atomic update changed 0 rows -> somebody else got it first.
        when(listingRepository.claimIfAvailable(eq(10L), eq(ListingStatus.CLAIMED),
                eq(ListingStatus.AVAILABLE), any())).thenReturn(0);

        assertThrows(ConflictException.class,
                () -> claimService.claim("ngo@demo.com", 10L));
        verify(claimRepository, never()).save(any());
    }

    @Test
    void claim_throws403_forUnverifiedReceiver() {
        User unverified = new User("New Hope", "newhope@demo.com", "hash", "9000000007",
                Role.RECEIVER, "New Hope Foundation", "Yelahanka", false);
        unverified.setId(3L);
        when(authService.getUserByEmail("newhope@demo.com")).thenReturn(unverified);

        assertThrows(ForbiddenException.class,
                () -> claimService.claim("newhope@demo.com", 10L));
        verify(listingRepository, never()).claimIfAvailable(any(), any(), any(), any());
    }

    @Test
    void claim_throws409_forExpiredListing() {
        listing.setExpiresAt(LocalDateTime.now().minusMinutes(5));
        when(authService.getUserByEmail("ngo@demo.com")).thenReturn(verifiedReceiver);
        when(listingRepository.findById(10L)).thenReturn(Optional.of(listing));

        assertThrows(ConflictException.class,
                () -> claimService.claim("ngo@demo.com", 10L));
    }

    @Test
    void verifyPickup_completesHandover_withCorrectCode() {
        Claim claim = activeClaim();
        when(claimRepository.findById(100L)).thenReturn(Optional.of(claim));
        when(pickupCodeUtil.matches("123456", "hashed-code")).thenReturn(true);
        when(claimRepository.save(any(Claim.class))).thenAnswer(inv -> inv.getArgument(0));
        when(listingRepository.save(any(FoodListing.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        ClaimResponse response = claimService.verifyPickup("donor@demo.com", 100L, "123456");

        assertEquals(ClaimStatus.COMPLETED, response.status());
        assertEquals(ListingStatus.PICKED_UP, listing.getStatus());
    }

    @Test
    void verifyPickup_wrongCode_countsAttemptAndThrows400() {
        Claim claim = activeClaim();
        when(claimRepository.findById(100L)).thenReturn(Optional.of(claim));
        when(pickupCodeUtil.matches("999999", "hashed-code")).thenReturn(false);
        when(claimRepository.save(any(Claim.class))).thenAnswer(inv -> inv.getArgument(0));

        assertThrows(BadRequestException.class,
                () -> claimService.verifyPickup("donor@demo.com", 100L, "999999"));
        assertEquals(1, claim.getCodeAttempts());
        assertEquals(ClaimStatus.ACTIVE, claim.getStatus());
    }

    @Test
    void cancelClaim_returnsListingToAvailable_whenNotExpired() {
        Claim claim = activeClaim();
        when(claimRepository.findById(100L)).thenReturn(Optional.of(claim));
        when(claimRepository.save(any(Claim.class))).thenAnswer(inv -> inv.getArgument(0));
        when(listingRepository.save(any(FoodListing.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        claimService.cancelClaim("ngo@demo.com", 100L);

        assertEquals(ClaimStatus.CANCELLED, claim.getStatus());
        assertEquals(ListingStatus.AVAILABLE, listing.getStatus());
    }

    @Test
    void cancelClaim_expiresListing_whenExpiryAlreadyPassed() {
        Claim claim = activeClaim();
        listing.setExpiresAt(LocalDateTime.now().minusMinutes(1));
        when(claimRepository.findById(100L)).thenReturn(Optional.of(claim));
        when(claimRepository.save(any(Claim.class))).thenAnswer(inv -> inv.getArgument(0));
        when(listingRepository.save(any(FoodListing.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        claimService.cancelClaim("ngo@demo.com", 100L);

        assertEquals(ListingStatus.EXPIRED, listing.getStatus());
    }

    private Claim activeClaim() {
        listing.setStatus(ListingStatus.CLAIMED);
        Claim claim = new Claim();
        claim.setId(100L);
        claim.setListing(listing);
        claim.setReceiver(verifiedReceiver);
        claim.setPickupCodeHash("hashed-code");
        claim.setStatus(ClaimStatus.ACTIVE);
        return claim;
    }
}
