package org.example.cli;

import org.example.model.exception.DomainException;
import org.example.repository.DataAccessException;

import java.util.List;
import java.util.Objects;

/**
 * Presentation Layer coordinator dispatching menu handling to registered {@link MenuHandler}s (SRP &amp; OCP).
 * Distinguishes domain errors from infrastructure {@link DataAccessException} failures.
 */
public class ConsoleApp {
    private final List<MenuHandler> menuHandlers;
    private final SessionContext sessionContext;
    private final ConsoleView view;

    public ConsoleApp(List<MenuHandler> menuHandlers,
                      SessionContext sessionContext,
                      ConsoleView view) {
        this.menuHandlers = List.copyOf(Objects.requireNonNull(menuHandlers, "menuHandlers must not be null"));
        this.sessionContext = Objects.requireNonNull(sessionContext, "sessionContext must not be null");
        this.view = Objects.requireNonNull(view, "view must not be null");
    }

    public void run() {
        view.showBanner();
        boolean running = true;
        while (running) {
            try {
                MenuHandler handler = menuHandlers.stream()
                        .filter(h -> h.supports(sessionContext.getCurrentUser()))
                        .findFirst()
                        .orElseThrow(() -> new IllegalStateException("هیچ منوی مناسبی برای وضعیت فعلی کاربر یافت نشد."));
                running = handler.handle(sessionContext);
            } catch (DomainException e) {
                view.showDomainError(e.getMessage());
            } catch (DataAccessException e) {
                view.showDataAccessError(e.getMessage());
            } catch (IllegalStateException e) {
                running = false;
            }
        }
        view.showMessage("خدانگهدار!");
    }
}
