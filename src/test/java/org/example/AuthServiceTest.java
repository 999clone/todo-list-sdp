package org.example;

import org.example.cli.SessionContext;
import org.example.model.entity.User;
import org.example.model.exception.AuthenticationException;
import org.example.model.exception.BusinessRuleException;
import org.example.model.exception.ValidationException;
import org.example.repository.inmemory.InMemoryUserRepository;
import org.example.service.AuthService;
import org.example.service.security.PasswordHasher;
import org.example.service.security.SaltedSha256PasswordHasher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.*;

class AuthServiceTest {
    private static final Clock FIXED_CLOCK = Clock.fixed(Instant.parse("2027-01-01T08:00:00Z"), ZoneOffset.UTC);

    private AuthService authService;
    private PasswordHasher hasher;

    @BeforeEach
    void setUp() {
        hasher = new SaltedSha256PasswordHasher();
        authService = new AuthService(new InMemoryUserRepository(), hasher, FIXED_CLOCK);
    }

    @Test
    @DisplayName("US 1: Registers user with trimmed unique username and salted hash")
    void registerSuccessAndSaltedHash() {
        User u1 = authService.register("  shervin  ", "Secret123");
        User u2 = authService.register("sara", "Secret123");

        assertEquals("shervin", u1.getUsername().getValue());
        assertNotEquals("Secret123", u1.getPasswordHash());
        assertNotEquals(u1.getPasswordHash(), u2.getPasswordHash(), "Salted hashes must differ for identical passwords");
        assertTrue(hasher.matches("Secret123", u1.getPasswordHash()));
        assertFalse(hasher.matches("WrongPass", u1.getPasswordHash()));
        assertFalse(u1.toString().contains(u1.getPasswordHash()), "toString must never leak password hash");
    }

    @Test
    @DisplayName("US 1: Rejects empty username, duplicate trimmed/case-variant username, and short/blank password")
    void registerValidation() {
        authService.register("shervin", "password123");

        assertThrows(ValidationException.class, () -> authService.register(null, "password123"));
        assertThrows(ValidationException.class, () -> authService.register("   ", "password123"));
        assertThrows(BusinessRuleException.class, () -> authService.register("  shervin ", "different123"));
        assertThrows(BusinessRuleException.class, () -> authService.register("SHERVIN", "different123"));
        assertThrows(ValidationException.class, () -> authService.register("ali", null));
        assertThrows(ValidationException.class, () -> authService.register("ali", "        "));
        assertThrows(ValidationException.class, () -> authService.register("ali", "1234567"));
        assertThrows(ValidationException.class, () -> authService.register("emoji", "😀😀😀😀"),
                "4 emojis are 4 Unicode code points, not 8 characters");
    }

    @Test
    @DisplayName("US 2 & US 3: Login succeeds only with valid credentials; failure stays guest; logout blocks protected ops")
    void loginAndLogoutGuard() {
        User registered = authService.register("shervin", "StrongPass9");
        SessionContext session = new SessionContext();
        assertTrue(session.isGuest());

        assertThrows(AuthenticationException.class, () -> authService.login("shervin", "wrongPass"));
        assertThrows(AuthenticationException.class, () -> authService.login("unknown", "StrongPass9"));
        assertThrows(AuthenticationException.class, () -> authService.login("  ", "StrongPass9"));
        assertTrue(session.isGuest(), "Failed login must keep user as guest");

        User authenticated = authService.login("  Shervin  ", "StrongPass9");
        assertEquals(registered.getId(), authenticated.getId());
        session.login(authenticated);
        assertEquals(registered.getId(), session.requireAuthenticatedUserId());

        session.logout();
        assertTrue(session.isGuest());
        assertThrows(AuthenticationException.class, session::requireAuthenticatedUserId);
    }
}
