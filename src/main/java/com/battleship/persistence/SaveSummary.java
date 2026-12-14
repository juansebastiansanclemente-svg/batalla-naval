package com.battleship.persistence;

import com.battleship.model.GameState;
import com.battleship.model.GameStatus;
import java.util.Objects;

/**
 * Lightweight description of a saved match.
 *
 * <p>It exposes the nickname and the sunk-ship counters required by HU-5
 * without forcing the start screen to deserialize both boards.</p>
 *
 * @param nickname          human player nickname
 * @param status            status of the saved match
 * @param humanShipsSunk    enemy ships sunk by the human player
 * @param machineShipsSunk  human ships sunk by the machine
 * @param shots             total number of shots in the history
 * @param savedAt           epoch milliseconds of the last automatic save
 * @author Batalla Naval team
 */
public record SaveSummary(
        String nickname,
        GameStatus status,
        int humanShipsSunk,
        int machineShipsSunk,
        long shots,
        long savedAt) {

    /**
     * Creates the summary from a complete state.
     *
     * @param state state to summarize
     * @return summary of the state
     */
    public static SaveSummary from(GameState state) {
        Objects.requireNonNull(state, "state");
        return new SaveSummary(
                state.getHumanPlayer().getNickname(),
                state.getStatus(),
                state.getHumanPlayer().getShipsSunk(),
                state.getMachinePlayer().getShipsSunk(),
                state.getHistory().size(),
                state.getLastSavedAt());
    }

    /**
     * @return {@code true} when the saved match already has a winner
     */
    public boolean isFinished() {
        return status.isFinished();
    }

    /**
     * @return total number of sunk ships of both fleets
     */
    public int totalSunkShips() {
        return humanShipsSunk + machineShipsSunk;
    }
}
