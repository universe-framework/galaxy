package eu.lpinto.universe.controllers.exceptions;

/**
 * Represents a login attempt against an account that has been deleted (soft-deleted). Distinct from
 * an unknown account or invalid credentials: the account existed but is intentionally gone, so the
 * API should answer with HTTP 410 Gone rather than a generic error.
 *
 * @author David Ferreira
 */
public class AccountDeletedException extends Exception {

    private static final long serialVersionUID = 1L;

    public AccountDeletedException() {
        super("Account is deleted.");
    }

    public AccountDeletedException(final String message) {
        super(message);
    }
}
