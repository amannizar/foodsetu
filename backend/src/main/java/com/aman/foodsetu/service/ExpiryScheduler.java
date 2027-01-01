package com.aman.foodsetu.service;

import com.aman.foodsetu.entity.ClaimStatus;
import com.aman.foodsetu.entity.ListingStatus;
import com.aman.foodsetu.repository.ClaimRepository;
import com.aman.foodsetu.repository.FoodListingRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Cooked food has a short safe window. Every 5 minutes this job moves
 * listings past their expiry time to EXPIRED (and their active claims
 * too), so nobody can claim or collect food that is no longer safe.
 *
 * Rows are never deleted — expired listings stay for history and stats.
 */
@Component
public class ExpiryScheduler {

    private static final Logger log = LoggerFactory.getLogger(ExpiryScheduler.class);

    private final FoodListingRepository listingRepository;
    private final ClaimRepository claimRepository;

    public ExpiryScheduler(FoodListingRepository listingRepository,
                           ClaimRepository claimRepository) {
        this.listingRepository = listingRepository;
        this.claimRepository = claimRepository;
    }

    /** fixedRate = 300000 ms = every 5 minutes. */
    @Scheduled(fixedRate = 300_000)
    @Transactional
    public void expireOldListings() {
        LocalDateTime now = LocalDateTime.now();
        List<ListingStatus> expirable =
                List.of(ListingStatus.AVAILABLE, ListingStatus.CLAIMED);

        // Claims first, while their listings still show the old status
        // that the claim query matches on.
        int expiredClaims = claimRepository.expireActiveClaims(
                ClaimStatus.EXPIRED, ClaimStatus.ACTIVE, expirable, now);
        int expiredListings = listingRepository.expireListings(
                ListingStatus.EXPIRED, expirable, now);

        if (expiredListings > 0 || expiredClaims > 0) {
            log.info("Expiry job: {} listing(s) and {} claim(s) expired",
                    expiredListings, expiredClaims);
        }
    }
}
