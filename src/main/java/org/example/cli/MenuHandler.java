package org.example.cli;

import org.example.model.entity.User;

/**
 * Strategy interface for role/state-specific CLI menus (OCP, LSP, ISP).
 * New menu modes can be added without modifying {@link ConsoleApp}.
 */
public interface MenuHandler {

    /**
     * Indicates whether this handler applies to the given session user ({@code null} means guest).
     */
    boolean supports(User currentUser);

    /**
     * Displays the menu and executes one user action.
     *
     * @return {@code true} to keep the application running, {@code false} to exit
     */
    boolean handle(SessionContext sessionContext);
}
