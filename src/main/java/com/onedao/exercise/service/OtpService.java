package com.onedao.exercise.service;

import com.onedao.exercise.exception.ApiException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Generates and verifies 6-digit one-time passwords, held in memory. */
@Service
public class OtpService {
    private static final Logger log = LoggerFactory.getLogger(OtpService.class);
    private final SecureRandom random = new SecureRandom();
    private final Map<String, Entry> store = new ConcurrentHashMap<>();
    private final long expirySeconds;
    private final int maxAttempts;

    private static final class Entry {
        final String code; final Instant expiresAt; int attempts;
        Entry(String code, Instant expiresAt) { this.code = code; this.expiresAt = expiresAt; }
    }

    public OtpService(@Value("${app.otp.expiry-seconds:300}") long expirySeconds,
                      @Value("${app.otp.max-attempts:5}") int maxAttempts) {
        this.expirySeconds = expirySeconds;
        this.maxAttempts = maxAttempts;
    }

    public String generate(String username) {
        String code = String.format("%06d", random.nextInt(1_000_000));
        store.put(key(username), new Entry(code, Instant.now().plusSeconds(expirySeconds)));
        // No mail/SMS provider in this exercise: the OTP is logged instead of delivered.
        log.info("OTP for user '{}' is {} (valid {}s)", username, code, expirySeconds);
        return code;
    }

    public void verify(String username, String code) {
        String k = key(username);
        Entry e = store.get(k);
        if (e == null) throw ApiException.badRequest("No active OTP. Request a new one.");
        synchronized (e) {
            if (Instant.now().isAfter(e.expiresAt)) {
                store.remove(k);
                throw ApiException.badRequest("OTP has expired. Request a new one.");
            }
            if (e.attempts >= maxAttempts) {
                store.remove(k);
                throw ApiException.badRequest("Too many invalid attempts. Request a new OTP.");
            }
            if (!MessageDigest.isEqual(e.code.getBytes(), code.getBytes())) {
                e.attempts++;
                throw ApiException.badRequest("Invalid OTP. Attempts left: " + (maxAttempts - e.attempts));
            }
            store.remove(k);
        }
    }

    private static String key(String s) { return s.trim().toLowerCase(Locale.ROOT); }
}
