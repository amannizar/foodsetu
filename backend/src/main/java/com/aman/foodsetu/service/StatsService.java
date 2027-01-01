package com.aman.foodsetu.service;

import com.aman.foodsetu.dto.MyStatsResponse;
import com.aman.foodsetu.dto.PublicStatsResponse;
import com.aman.foodsetu.entity.ClaimStatus;
import com.aman.foodsetu.entity.ListingStatus;
import com.aman.foodsetu.entity.Role;
import com.aman.foodsetu.entity.User;
import com.aman.foodsetu.repository.ClaimRepository;
import com.aman.foodsetu.repository.FoodListingRepository;
import com.aman.foodsetu.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Impact numbers for the home page and personal dashboards. */
@Service
public class StatsService {

    private final FoodListingRepository listingRepository;
    private final ClaimRepository claimRepository;
    private final UserRepository userRepository;
    private final AuthService authService;

    public StatsService(FoodListingRepository listingRepository,
                        ClaimRepository claimRepository,
                        UserRepository userRepository,
                        AuthService authService) {
        this.listingRepository = listingRepository;
        this.claimRepository = claimRepository;
        this.userRepository = userRepository;
        this.authService = authService;
    }

    @Transactional(readOnly = true)
    public PublicStatsResponse publicStats() {
        return new PublicStatsResponse(
                listingRepository.sumServingsByStatus(ListingStatus.PICKED_UP),
                listingRepository.countByStatus(ListingStatus.PICKED_UP),
                listingRepository.count(),
                listingRepository.countByStatus(ListingStatus.AVAILABLE),
                userRepository.countByRole(Role.DONOR),
                userRepository.countByRole(Role.RECEIVER)
        );
    }

    @Transactional(readOnly = true)
    public MyStatsResponse myStats(String email) {
        User user = authService.getUserByEmail(email);
        return new MyStatsResponse(
                user.getRole(),
                user.isVerified(),
                listingRepository.countByDonor(user),
                listingRepository.sumServingsByDonorAndStatus(user, ListingStatus.PICKED_UP),
                claimRepository.countByReceiver(user),
                claimRepository.sumServingsByReceiverAndStatus(user, ClaimStatus.COMPLETED)
        );
    }
}
