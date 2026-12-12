package com.battleship.model;

/**
 * Visual and logical state of one board cell.
 *
 * @author Batalla Naval team
 */
public enum CellState {

    /** Empty water that has not been targeted. */
    EMPTY,

    /** The cell contains an intact ship. */
    SHIP,

    /** The cell was targeted and there was no ship. */
    MISS,

    /** The cell belongs to a ship that has been hit but is still afloat. */
    HIT,

    /** The cell belongs to a ship that has been completely destroyed. */
    SUNK;

    /**
     * @return {@code true} when the cell has already been targeted
     */
    public boolean isShot() {
        return this == MISS || this == HIT || this == SUNK;
    }

    /**
     * @return {@code true} when the cell contains a ship, intact or damaged
     */
    public boolean hasShip() {
        return this == SHIP || this == HIT || this == SUNK;
    }
}
