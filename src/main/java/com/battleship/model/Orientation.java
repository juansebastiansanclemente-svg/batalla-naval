package com.battleship.model;

/**
 * Orientation used when a ship is placed on the board.
 *
 * @author Batalla Naval team
 */
public enum Orientation {

    /** The ship grows from left to right. */
    HORIZONTAL("Horizontal"),

    /** The ship grows from top to bottom. */
    VERTICAL("Vertical");

    private final String displayName;

    Orientation(String displayName) {
        this.displayName = displayName;
    }

    /**
     * @return label suitable for the user interface
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * @return the opposite orientation
     */
    public Orientation toggle() {
        return this == HORIZONTAL ? VERTICAL : HORIZONTAL;
    }
}
