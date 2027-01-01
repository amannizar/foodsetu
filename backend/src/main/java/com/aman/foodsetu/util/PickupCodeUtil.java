package com.aman.foodsetu.util;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/**
 * Generates and hashes the 6-digit pickup code.
 *
 * The plain code is shown to the receiver exactly once (in the claim
 * response). Only its SHA-256 hash is stored, so even someone reading
 * the database cannot learn the code.
 */
@Component
public class PickupCodeUtil {

    private final SecureRandom random = new SecureRandom();

    /** Random 6-digit code, e.g. "042817" (leading zeros kept). */
    public String generateCode() {
        int number = random.nextInt(1_000_000);
        return String.format("%06d", number);
    }

    /** SHA-256 hex hash of a code, for storage and comparison. */
    public String hash(String code) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(code.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : digest) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }

    /** Constant-work comparison of a typed code against the stored hash. */
    public boolean matches(String typedCode, String storedHash) {
        return MessageDigest.isEqual(
                hash(typedCode).getBytes(StandardCharsets.UTF_8),
                storedHash.getBytes(StandardCharsets.UTF_8));
    }
}
