package com.aman.foodsetu.repository;

import com.aman.foodsetu.entity.FoodListing;
import com.aman.foodsetu.entity.FoodType;
import com.aman.foodsetu.entity.ListingStatus;
import com.aman.foodsetu.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface FoodListingRepository extends JpaRepository<FoodListing, Long> {

    /**
     * Browse query. Every filter is optional: when a parameter is null,
     * that condition is skipped. Sorting (expiry soonest first) and
     * pagination come from the Pageable passed by the service.
     */
    @Query("SELECT f FROM FoodListing f WHERE f.status = :status " +
            "AND (:area IS NULL OR f.pickupArea = :area) " +
            "AND (:type IS NULL OR f.foodType = :type) " +
            "AND (:minServings IS NULL OR f.servings >= :minServings)")
    Page<FoodListing> browse(@Param("status") ListingStatus status,
                             @Param("area") String area,
                             @Param("type") FoodType type,
                             @Param("minServings") Integer minServings,
                             Pageable pageable);

    List<FoodListing> findByDonorOrderByCreatedAtDesc(User donor);

    /**
     * THE double-claim guard.
     *
     * This single UPDATE only succeeds while the listing is still
     * AVAILABLE. If two receivers claim at the same moment, the database
     * lets exactly one update change the row; the other changes 0 rows
     * and the service returns HTTP 409.
     *
     * @return 1 if this caller won the claim, 0 if someone else did
     */
    @Modifying
    @Query("UPDATE FoodListing f SET f.status = :claimed, f.version = f.version + 1, " +
            "f.updatedAt = :now WHERE f.id = :id AND f.status = :available")
    int claimIfAvailable(@Param("id") Long id,
                         @Param("claimed") ListingStatus claimed,
                         @Param("available") ListingStatus available,
                         @Param("now") LocalDateTime now);

    /**
     * Bulk-expire listings whose safe window has passed.
     * Called by the scheduler every 5 minutes.
     *
     * @return how many listings were expired
     */
    @Modifying
    @Query("UPDATE FoodListing f SET f.status = :expired, f.updatedAt = :now " +
            "WHERE f.status IN :statuses AND f.expiresAt < :now")
    int expireListings(@Param("expired") ListingStatus expired,
                       @Param("statuses") List<ListingStatus> statuses,
                       @Param("now") LocalDateTime now);

    long countByStatus(ListingStatus status);

    /** Live listings still inside their safe window (demo freshness check). */
    long countByStatusAndExpiresAtAfter(ListingStatus status, LocalDateTime time);

    /** Total servings across all listings in a given status (e.g. rescued food). */
    @Query("SELECT COALESCE(SUM(f.servings), 0) FROM FoodListing f WHERE f.status = :status")
    long sumServingsByStatus(@Param("status") ListingStatus status);

    /** One donor's total servings in a given status (e.g. their donations). */
    @Query("SELECT COALESCE(SUM(f.servings), 0) FROM FoodListing f " +
            "WHERE f.donor = :donor AND f.status = :status")
    long sumServingsByDonorAndStatus(@Param("donor") User donor,
                                     @Param("status") ListingStatus status);

    long countByDonor(User donor);
}
