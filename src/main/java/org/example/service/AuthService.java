package org.example.service;

import org.example.model.entity.User;
import org.example.model.exception.AuthenticationException;
import org.example.model.exception.BusinessRuleException;
import org.example.model.exception.ValidationException;
import org.example.model.value.Username;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.HexFormat;

/**
 * Initial (v1) authentication service covering US 1 and US 2.
 * Directly depends on concrete InMemoryDataStore and embeds hashing logic (refactored in Stage 3).
 */
public class AuthService {
    public static final int MIN_PASSWORD_LENGTH = 8;

    private final InMemoryDataStore dataStore;
    private final SecureRandom random = new SecureRandom();

    public AuthService(InMemoryDataStore dataStore) {
        this.dataStore = dataStore;
    }

    public User register(String rawUsername, String rawPassword) {
        Username username = new Username(rawUsername);
        validatePassword(rawPassword);

        boolean duplicate = dataStore.users.values().stream()
                .anyMatch(u -> u.getUsername().equals(username));
        if (duplicate) {
            throw new BusinessRuleException("این نام کاربری قبلاً ثبت شده است.");
        }

        String hash = hashPassword(rawPassword);
        User user = new User(dataStore.nextUserId(), username, hash, LocalDateTime.now());
        dataStore.users.put(user.getId(), user);
        return user;
    }

    public User login(String rawUsername, String rawPassword) {
        if (rawUsername == null || rawUsername.trim().isEmpty() || rawPassword == null || rawPassword.isEmpty()) {
            throw new AuthenticationException("نام کاربری یا رمز عبور نادرست است.");
        }
        Username username = new Username(rawUsername);
        User user = dataStore.users.values().stream()
                .filter(u -> u.getUsername().equals(username))
                .findFirst()
                .orElseThrow(() -> new AuthenticationException("نام کاربری یا رمز عبور نادرست است."));

        if (!matches(rawPassword, user.getPasswordHash())) {
            throw new AuthenticationException("نام کاربری یا رمز عبور نادرست است.");
        }
        return user;
    }

    private void validatePassword(String rawPassword) {
        if (rawPassword == null || rawPassword.isBlank()) {
            throw new ValidationException("رمز عبور الزامی است و نمی‌تواند خالی باشد.");
        }
        int charCount = rawPassword.codePointCount(0, rawPassword.length());
        if (charCount < MIN_PASSWORD_LENGTH) {
            throw new ValidationException("رمز عبور باید دست‌کم ۸ نویسه داشته باشد.");
        }
    }

    private String hashPassword(String rawPassword) {
        byte[] salt = new byte[16];
        random.nextBytes(salt);
        byte[] digest = sha256(salt, rawPassword);
        return HexFormat.of().formatHex(salt) + ":" + HexFormat.of().formatHex(digest);
    }

    private boolean matches(String rawPassword, String storedHash) {
        String[] parts = storedHash.split(":");
        if (parts.length != 2) return false;
        byte[] salt = HexFormat.of().parseHex(parts[0]);
        byte[] expected = HexFormat.of().parseHex(parts[1]);
        byte[] actual = sha256(salt, rawPassword);
        return MessageDigest.isEqual(expected, actual);
    }

    private byte[] sha256(byte[] salt, String rawPassword) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            return md.digest(rawPassword.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm unavailable", e);
        }
    }
}
