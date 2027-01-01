package org.example.service;

import org.example.model.entity.User;
import org.example.model.exception.AuthenticationException;
import org.example.model.exception.BusinessRuleException;
import org.example.model.exception.ValidationException;
import org.example.model.value.Username;
import org.example.repository.UserRepository;
import org.example.service.security.PasswordHasher;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Application service coordinating account registration and authentication (US 1, US 2).
 *
 * <p>Receives {@link UserRepository}, {@link PasswordHasher}, and {@link Clock} via constructor
 * injection (SRP &amp; DIP). Session teardown (US 3) lives in the presentation layer's
 * {@code SessionContext} so this service remains cleanly stateless.
 */
public class AuthService {
    public static final int MIN_PASSWORD_LENGTH = 8;
    private static final String INVALID_CREDENTIALS_MESSAGE = "نام کاربری یا رمز عبور نادرست است.";

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final Clock clock;

    public AuthService(UserRepository userRepository, PasswordHasher passwordHasher, Clock clock) {
        this.userRepository = Objects.requireNonNull(userRepository, "userRepository must not be null");
        this.passwordHasher = Objects.requireNonNull(passwordHasher, "passwordHasher must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    /**
     * Registers a new guest account (US 1).
     */
    public User register(String rawUsername, String rawPassword) {
        Username username = new Username(rawUsername);
        validatePassword(rawPassword);

        if (userRepository.existsByUsername(username)) {
            throw new BusinessRuleException("این نام کاربری قبلاً ثبت شده است.");
        }

        String passwordHash = passwordHasher.hash(rawPassword);
        User newUser = new User(
                userRepository.nextId(),
                username,
                passwordHash,
                LocalDateTime.now(clock)
        );
        return userRepository.save(newUser);
    }

    /**
     * Authenticates a user by trimmed username and raw password (US 2).
     * Never leaks whether the username or the password was wrong.
     */
    public User login(String rawUsername, String rawPassword) {
        if (rawUsername == null || rawUsername.trim().isEmpty() || rawPassword == null || rawPassword.isEmpty()) {
            throw new AuthenticationException(INVALID_CREDENTIALS_MESSAGE);
        }

        Username username = new Username(rawUsername);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new AuthenticationException(INVALID_CREDENTIALS_MESSAGE));

        if (!passwordHasher.matches(rawPassword, user.getPasswordHash())) {
            throw new AuthenticationException(INVALID_CREDENTIALS_MESSAGE);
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
}
