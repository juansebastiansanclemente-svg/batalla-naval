package com.battleship.model;

/**
 * Checked exception thrown when a shot targets an out-of-bounds coordinate
 * or a cell that has already been fired upon.
 *
 * @author Batalla Naval team
 */
public class InvalidShotException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception with a descriptive message.
     *
     * @param message explanation of why the shot is invalid
     */
    public InvalidShotException(String message) {
        super(message);
    }

    /**
     * Creates the exception with a descriptive message and underlying cause.
     *
     * @param message explanation of why the shot is invalid
     * @param cause   original cause
     */
    public InvalidShotException(String message, Throwable cause) {
        super(message, cause);
    }
}
