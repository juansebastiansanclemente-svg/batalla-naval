package com.battleship.model;

/**
 * Unchecked exception thrown when a ship cannot be placed on the board.
 *
 * @author Batalla Naval team
 */
public class InvalidPlacementException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception with a descriptive message.
     *
     * @param message explanation of the invalid placement
     */
    public InvalidPlacementException(String message) {
        super(message);
    }

    /**
     * Creates the exception with a message and an underlying cause.
     *
     * @param message explanation of the invalid placement
     * @param cause   original cause
     */
    public InvalidPlacementException(String message, Throwable cause) {
        super(message, cause);
    }
}
