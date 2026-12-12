package com.battleship.model;

/**
 * Result of firing at a board cell.
 *
 * @author Batalla Naval team
 */
public enum ShotOutcome {

    /** There was no ship in the targeted cell. */
    MISS("Agua"),

    /** A ship was hit but it still has intact cells. */
    HIT("Tocado"),

    /** The shot destroyed the last intact cell of a ship. */
    SUNK("Hundido"),

    /** The cell had already been targeted by a previous shot. */
    ALREADY_SHOT("Ya disparado"),

    /** The target is outside the board. */
    INVALID("Fuera del tablero");

    private final String displayName;

    ShotOutcome(String displayName) {
        this.displayName = displayName;
    }

    /**
     * @return label suitable for the user interface
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * @return {@code true} when the shot hit or sank a ship
     */
    public boolean isHitOrSunk() {
        return this == HIT || this == SUNK;
    }
}
