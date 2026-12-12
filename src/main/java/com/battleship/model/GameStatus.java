package com.battleship.model;

/**
 * Lifecycle state of a match.
 *
 * @author Batalla Naval team
 */
public enum GameStatus {

    /** The human player is still placing the fleet. */
    SETUP("Colocando la flota"),

    /** The game is running and shots are allowed. */
    IN_PROGRESS("Partida en curso"),

    /** The human player destroyed the whole enemy fleet. */
    HUMAN_WON("¡Ganaste!"),

    /** The machine destroyed the whole human fleet. */
    MACHINE_WON("La máquina ganó");

    private final String displayName;

    GameStatus(String displayName) {
        this.displayName = displayName;
    }

    /**
     * @return label suitable for the user interface
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * @return {@code true} if the game has a winner
     */
    public boolean isFinished() {
        return this == HUMAN_WON || this == MACHINE_WON;
    }

    /**
     * @return {@code true} if shots can be fired
     */
    public boolean isInProgress() {
        return this == IN_PROGRESS;
    }
}
