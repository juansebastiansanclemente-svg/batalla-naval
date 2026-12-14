package com.battleship.model;

/**
 * Identifies which side must play next.
 *
 * @author Batalla Naval team
 */
public enum Turn {

    /** Human player's turn. */
    HUMAN("Tu turno"),

    /** Machine's turn. */
    MACHINE("Turno de la máquina");

    private final String displayName;

    Turn(String displayName) {
        this.displayName = displayName;
    }

    /**
     * @return label suitable for the user interface
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * @return the other side
     */
    public Turn other() {
        return this == HUMAN ? MACHINE : HUMAN;
    }
}
