package com.battleship.persistence;

import com.battleship.model.GameState;
import java.util.Optional;

/**
 * Storage abstraction used to persist and recover matches.
 *
 * <p>The controller depends on this interface instead of a concrete file
 * implementation so the game logic stays testable and the storage strategy can
 * be replaced without touching the rules.</p>
 *
 * @author Batalla Naval team
 */
public interface GameRepository {

    /**
     * Persists the complete state of a match.
     *
     * <p>Implementations must overwrite the previous save. A new game therefore
     * replaces the old one instead of accumulating files.</p>
     *
     * @param state state to persist
     */
    void save(GameState state);

    /**
     * Reads the last saved match.
     *
     * @return the saved state, or an empty optional when no save exists
     */
    Optional<GameState> load();

    /**
     * Reads a lightweight summary of the last save, useful to offer the player
     * the option to continue before deserializing the whole match.
     *
     * @return summary of the saved match, or an empty optional when no save exists
     */
    Optional<SaveSummary> summary();

    /**
     * @return {@code true} when a saved match is available
     */
    boolean exists();

    /**
     * Removes the current save, if any.
     */
    void clear();
}
