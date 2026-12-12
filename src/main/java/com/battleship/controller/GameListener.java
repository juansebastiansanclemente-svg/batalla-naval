package com.battleship.controller;

import com.battleship.model.GameState;

/**
 * Listener used by the view to react to controller events without coupling the
 * controller to JavaFX.
 *
 * @author Batalla Naval team
 */
public interface GameListener {

    /**
     * Called after the game state changes.
     *
     * @param state current state
     */
    default void onStateChanged(GameState state) {
        // Optional callback.
    }

    /**
     * Called when the controller wants to show a message to the user.
     *
     * @param message message text
     * @param tone    visual tone of the message
     */
    default void onMessage(String message, MessageTone tone) {
        // Optional callback.
    }

    /**
     * Called once when a match ends.
     *
     * @param state final state
     */
    default void onGameFinished(GameState state) {
        // Optional callback.
    }
}
