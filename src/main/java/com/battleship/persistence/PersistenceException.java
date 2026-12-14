package com.battleship.persistence;

/**
 * Unchecked error raised when a match cannot be saved or recovered.
 *
 * <p>Persistence failures must never crash the JavaFX thread, so the
 * controller catches this exception, informs the player and keeps the match in
 * memory.</p>
 *
 * @author Batalla Naval team
 */
public final class PersistenceException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception.
     *
     * @param message human readable message
     * @param cause   original error
     */
    public PersistenceException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Creates the exception without a cause.
     *
     * @param message human readable message
     */
    public PersistenceException(String message) {
        super(message);
    }
}
