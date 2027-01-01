package org.example.cli;

import org.example.model.entity.User;
import org.example.model.exception.AuthenticationException;

/**
 * Holds the currently authenticated user session for the CLI layer (SRP &amp; US 3 guard).
 */
public class SessionContext {
    private User currentUser;

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isGuest() {
        return currentUser == null;
    }

    public void login(User user) {
        this.currentUser = user;
    }

    public void logout() {
        this.currentUser = null;
    }

    /**
     * Returns the authenticated user's id or throws {@link AuthenticationException} if logged out.
     * Enforces re-authentication for User Stories 4 to 12 after logout (US 3).
     */
    public long requireAuthenticatedUserId() {
        if (currentUser == null) {
            throw new AuthenticationException("برای انجام این عملیات ابتدا باید وارد حساب کاربری خود شوید.");
        }
        return currentUser.getId();
    }
}
