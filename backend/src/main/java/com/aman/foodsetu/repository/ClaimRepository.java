package com.aman.foodsetu.repository;

import com.aman.foodsetu.entity.Claim;
import com.aman.foodsetu.entity.ClaimStatus;
import com.aman.foodsetu.entity.FoodListing;
import com.aman.foodsetu.entity.ListingStatus;
import com.aman.foodsetu.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ClaimRepository extends JpaRepository<Claim, Long> {

    List<Claim> findByReceiverOrderByClaimedAtDesc(User receiver);

    /** The current active claim on a listing, if any (used on the donor dashboard). */
    Optional<Claim> findFirstByListingAndStatus(FoodListing listing, ClaimStatus status);

    long countByReceiver(User receiver);

    long countByReceiverAndStatus(User receiver, ClaimStatus status);

    /** Servings a receiver has actually collected (completed pickups). */
    @Query("SELECT COALESCE(SUM(c.listing.servings), 0) FROM Claim c " +
            "WHERE c.receiver = :receiver AND c.status = :status")
    long sumServingsByReceiverAndStatus(@Param("receiver") User receiver,
                                        @Param("status") ClaimStatus status);

    /**
     * Expire active claims whose listing's safe window has passed.
     * Runs in the scheduler just before the listings themselves expire.
     *
     * @return how many claims were expired
     */
    @Modifying
    @Query("UPDATE Claim c SET c.status = :expired WHERE c.status = :active " +
            "AND c.listing.id IN (SELECT f.id FROM FoodListing f " +
            "WHERE f.expiresAt < :now AND f.status IN :listingStatuses)")
    int expireActiveClaims(@Param("expired") ClaimStatus expired,
                           @Param("active") ClaimStatus active,
                           @Param("listingStatuses") List<ListingStatus> listingStatuses,
                           @Param("now") LocalDateTime now);
}
