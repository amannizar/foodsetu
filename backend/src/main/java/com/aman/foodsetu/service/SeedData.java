package com.aman.foodsetu.service;

import com.aman.foodsetu.entity.Claim;
import com.aman.foodsetu.entity.ClaimStatus;
import com.aman.foodsetu.entity.FoodListing;
import com.aman.foodsetu.entity.FoodType;
import com.aman.foodsetu.entity.ListingStatus;
import com.aman.foodsetu.entity.Role;
import com.aman.foodsetu.entity.User;
import com.aman.foodsetu.repository.ClaimRepository;
import com.aman.foodsetu.repository.FoodListingRepository;
import com.aman.foodsetu.repository.UserRepository;
import com.aman.foodsetu.util.PickupCodeUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Demo data, inserted once on first startup (only when the users table
 * is empty), so anyone opening the app sees a working product instead
 * of empty screens.
 *
 * Expiry times are relative to startup time, so the browse page always
 * shows live countdowns no matter when the app is opened.
 *
 * Demo accounts (password for all: demo123):
 *   donor@demo.com - donor (Sunrise Hostel, Hebbal)
 *   ngo@demo.com   - verified receiver (Annapurna Trust)
 *   admin@demo.com - admin
 * The pre-claimed seed listing can be verified with pickup code 123456.
 */
@Component
public class SeedData implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(SeedData.class);

    private final UserRepository userRepository;
    private final FoodListingRepository listingRepository;
    private final ClaimRepository claimRepository;
    private final PasswordEncoder passwordEncoder;
    private final PickupCodeUtil pickupCodeUtil;

    public SeedData(UserRepository userRepository,
                    FoodListingRepository listingRepository,
                    ClaimRepository claimRepository,
                    PasswordEncoder passwordEncoder,
                    PickupCodeUtil pickupCodeUtil) {
        this.userRepository = userRepository;
        this.listingRepository = listingRepository;
        this.claimRepository = claimRepository;
        this.passwordEncoder = passwordEncoder;
        this.pickupCodeUtil = pickupCodeUtil;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            // Already seeded. Demo listings expire within hours, so on a
            // later restart add a fresh batch if none are live anymore -
            // otherwise the public demo browse page would look empty.
            refreshDemoListingsIfStale();
            return;
        }
        log.info("Seeding FoodSetu demo data...");
        LocalDateTime now = LocalDateTime.now();
        String password = passwordEncoder.encode("demo123");

        User admin = saveUser("FoodSetu Admin", "admin@demo.com", password,
                "9000000001", Role.ADMIN, "FoodSetu", "Bengaluru", true);
        User hostel = saveUser("Ramesh Kumar", "donor@demo.com", password,
                "9000000002", Role.DONOR, "Sunrise Hostel", "Hebbal", true);
        User hotel = saveUser("Priya Nair", "hotel@demo.com", password,
                "9000000003", Role.DONOR, "Malabar Hotel", "Koramangala", true);
        User pg = saveUser("Arun Shetty", "pg@demo.com", password,
                "9000000004", Role.DONOR, "Green View PG", "Whitefield", true);

        User ngo = saveUser("Annapurna Trust", "ngo@demo.com", password,
                "9000000005", Role.RECEIVER, "Annapurna Trust", "Hebbal", true);
        User kitchen = saveUser("Seva Kitchen", "kitchen@demo.com", password,
                "9000000006", Role.RECEIVER, "Seva Community Kitchen", "Majestic", true);
        // One unverified receiver so the admin panel has something to approve.
        saveUser("New Hope Foundation", "newhope@demo.com", password,
                "9000000007", Role.RECEIVER, "New Hope Foundation", "Yelahanka", false);

        seedAvailableListings(hostel, hotel, pg, now);

        // --- One already-claimed listing (donor can verify code 123456) ---
        FoodListing claimed = saveListing(hostel, "Pongal + Vada", FoodType.VEG, 80,
                now.minusMinutes(45), now.plusHours(2).plusMinutes(45),
                "Hebbal", "Sunrise Hostel, 12th Cross, Hebbal",
                "Function surplus, large quantity.",
                ListingStatus.CLAIMED);
        Claim activeClaim = new Claim();
        activeClaim.setListing(claimed);
        activeClaim.setReceiver(ngo);
        activeClaim.setPickupCodeHash(pickupCodeUtil.hash("123456"));
        activeClaim.setStatus(ClaimStatus.ACTIVE);
        claimRepository.save(activeClaim);

        // --- Completed pickups so impact stats show real numbers ---
        completePickup(hotel, kitchen, "Veg Meals (Sadya)", FoodType.VEG, 120,
                now.minusDays(1), "Koramangala");
        completePickup(pg, ngo, "Rice + Dal + Sabzi", FoodType.VEG, 55,
                now.minusDays(2), "Whitefield");
        completePickup(hostel, ngo, "Chicken Biryani", FoodType.NON_VEG, 90,
                now.minusDays(3), "Hebbal");

        // --- One expired listing (history stays visible to the donor) ---
        saveListing(pg, "Upma + Coffee", FoodType.VEG, 20,
                now.minusHours(8), now.minusHours(5),
                "Whitefield", "Green View PG, ITPL Main Road, Whitefield",
                null, ListingStatus.EXPIRED);

        log.info("Seed data ready. Demo logins: donor@demo.com / ngo@demo.com / "
                + "admin@demo.com (password: demo123). Admin id={}", admin.getId());
    }


    /** The 7 demo listings shown on the browse page, expiry relative to now. */
    private void seedAvailableListings(User hostel, User hotel, User pg, LocalDateTime now) {
        // --- Available listings with live countdowns ---
        saveListing(hostel, "Veg Biryani + Raita", FoodType.VEG, 60,
                now.minusHours(1), now.plusMinutes(55),
                "Hebbal", "Sunrise Hostel, 12th Cross, Hebbal",
                "Packed in steel containers. Please bring bags.",
                ListingStatus.AVAILABLE);
        saveListing(hotel, "Chicken Curry + Rice", FoodType.NON_VEG, 40,
                now.minusMinutes(40), now.plusHours(2).plusMinutes(20),
                "Koramangala", "Malabar Hotel, 80 Feet Road, Koramangala",
                "Lunch surplus, still hot.",
                ListingStatus.AVAILABLE);
        saveListing(pg, "Idli + Sambar (Breakfast)", FoodType.VEG, 35,
                now.minusMinutes(90), now.plusHours(1).plusMinutes(30),
                "Whitefield", "Green View PG, ITPL Main Road, Whitefield",
                null, ListingStatus.AVAILABLE);
        saveListing(hostel, "Egg Fried Rice", FoodType.EGG, 25,
                now.minusMinutes(30), now.plusHours(3),
                "Hebbal", "Sunrise Hostel, 12th Cross, Hebbal",
                "Dinner surplus from mess.",
                ListingStatus.AVAILABLE);
        saveListing(hotel, "Masala Dosa Batter + Chutney", FoodType.VEG, 50,
                now.minusHours(2), now.plusHours(4),
                "Koramangala", "Malabar Hotel, 80 Feet Road, Koramangala",
                "Batter is fresh, chutney packed separately.",
                ListingStatus.AVAILABLE);
        saveListing(pg, "Chapati + Mixed Veg Curry", FoodType.VEG, 45,
                now.minusMinutes(50), now.plusHours(5),
                "Whitefield", "Green View PG, ITPL Main Road, Whitefield",
                null, ListingStatus.AVAILABLE);
        saveListing(hotel, "Fish Curry Meals", FoodType.NON_VEG, 30,
                now.minusMinutes(20), now.plusHours(2),
                "Indiranagar", "Malabar Hotel branch, 100 Feet Road, Indiranagar",
                "Kerala style, packed meals.",
                ListingStatus.AVAILABLE);
    }

    /**
     * If every demo listing has expired (app restarted days later), add a
     * fresh batch using the existing demo donor accounts. Real user data
     * is never touched: this only runs when the demo donors exist and no
     * live AVAILABLE listing remains.
     */
    private void refreshDemoListingsIfStale() {
        long live = listingRepository.countByStatusAndExpiresAtAfter(
                ListingStatus.AVAILABLE, LocalDateTime.now());
        if (live > 0) {
            return;
        }
        var hostel = userRepository.findByEmail("donor@demo.com");
        var hotel = userRepository.findByEmail("hotel@demo.com");
        var pg = userRepository.findByEmail("pg@demo.com");
        if (hostel.isEmpty() || hotel.isEmpty() || pg.isEmpty()) {
            return; // not a demo database - leave it alone
        }
        log.info("No live demo listings left - seeding a fresh batch...");
        seedAvailableListings(hostel.get(), hotel.get(), pg.get(), LocalDateTime.now());
    }

    private User saveUser(String name, String email, String passwordHash, String phone,
                          Role role, String organisation, String area, boolean verified) {
        return userRepository.save(new User(name, email, passwordHash, phone,
                role, organisation, area, verified));
    }

    private FoodListing saveListing(User donor, String foodName, FoodType type, int servings,
                                    LocalDateTime preparedAt, LocalDateTime expiresAt,
                                    String area, String address, String note,
                                    ListingStatus status) {
        FoodListing listing = new FoodListing();
        listing.setDonor(donor);
        listing.setFoodName(foodName);
        listing.setFoodType(type);
        listing.setServings(servings);
        listing.setPreparedAt(preparedAt);
        listing.setExpiresAt(expiresAt);
        listing.setPickupArea(area);
        listing.setPickupAddress(address);
        listing.setNote(note);
        listing.setStatus(status);
        return listingRepository.save(listing);
    }

    private void completePickup(User donor, User receiver, String foodName,
                                FoodType type, int servings, LocalDateTime when,
                                String area) {
        FoodListing listing = saveListing(donor, foodName, type, servings,
                when, when.plusHours(3), area,
                donor.getOrganisation() + ", " + area, null,
                ListingStatus.PICKED_UP);
        Claim claim = new Claim();
        claim.setListing(listing);
        claim.setReceiver(receiver);
        claim.setPickupCodeHash(pickupCodeUtil.hash("000000"));
        claim.setStatus(ClaimStatus.COMPLETED);
        claim.setClaimedAt(when.plusMinutes(30));
        claim.setCompletedAt(when.plusHours(1));
        claimRepository.save(claim);
    }
}
