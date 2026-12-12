package com.battleship.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Complete state of a battleship match.
 *
 * <p>This object contains everything required to restore a game: both boards,
 * both players, the current turn, the status, the shot history and the last
 * save time. It deliberately contains no JavaFX or controller objects so it can
 * be serialized safely.</p>
 *
 * @author Batalla Naval team
 */
public final class GameState implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Version of the serialized format. */
    public static final long CURRENT_VERSION = 1L;

    private final long version;
    private final Player humanPlayer;
    private final Player machinePlayer;
    private final Board humanBoard;
    private final Board machineBoard;
    private final List<ShotRecord> history;
    private Turn currentTurn;
    private GameStatus status;
    private long lastSavedAt;

    /**
     * Creates a new game in the setup phase.
     *
     * @param humanPlayer   human player
     * @param machinePlayer machine player
     * @param humanBoard    board that belongs to the human player
     * @param machineBoard  board that belongs to the machine
     */
    public GameState(Player humanPlayer, Player machinePlayer, Board humanBoard, Board machineBoard) {
        this.version = CURRENT_VERSION;
        this.humanPlayer = Objects.requireNonNull(humanPlayer, "humanPlayer");
        this.machinePlayer = Objects.requireNonNull(machinePlayer, "machinePlayer");
        this.humanBoard = Objects.requireNonNull(humanBoard, "humanBoard");
        this.machineBoard = Objects.requireNonNull(machineBoard, "machineBoard");
        this.history = new ArrayList<>();
        this.currentTurn = Turn.HUMAN;
        this.status = GameStatus.SETUP;
    }

    /**
     * @return serialized format version
     */
    public long getVersion() {
        return version;
    }

    /**
     * @return human player
     */
    public Player getHumanPlayer() {
        return humanPlayer;
    }

    /**
     * @return machine player
     */
    public Player getMachinePlayer() {
        return machinePlayer;
    }

    /**
     * @return board where the human fleet is placed
     */
    public Board getHumanBoard() {
        return humanBoard;
    }

    /**
     * @return board where the machine fleet is placed
     */
    public Board getMachineBoard() {
        return machineBoard;
    }

    /**
     * @return current turn
     */
    public Turn getCurrentTurn() {
        return currentTurn;
    }

    /**
     * Changes the current turn.
     *
     * @param currentTurn new turn
     */
    public void setCurrentTurn(Turn currentTurn) {
        this.currentTurn = Objects.requireNonNull(currentTurn, "currentTurn");
    }

    /**
     * @return match status
     */
    public GameStatus getStatus() {
        return status;
    }

    /**
     * Changes the match status.
     *
     * @param status new status
     */
    public void setStatus(GameStatus status) {
        this.status = Objects.requireNonNull(status, "status");
    }

    /**
     * @return {@code true} when the match has a winner
     */
    public boolean isFinished() {
        return status.isFinished();
    }

    /**
     * @return immutable view of the shot history
     */
    public List<ShotRecord> getHistory() {
        return Collections.unmodifiableList(history);
    }

    /**
     * Adds a shot to the history.
     *
     * @param shot shot record
     */
    public void addShot(ShotRecord shot) {
        history.add(Objects.requireNonNull(shot, "shot"));
    }

    /**
     * @return epoch milliseconds of the last automatic save, or zero when the
     *         game has not been saved yet
     */
    public long getLastSavedAt() {
        return lastSavedAt;
    }

    /**
     * Marks the game as saved.
     *
     * @param epochMillis save time in epoch milliseconds
     */
    public void markSaved(long epochMillis) {
        this.lastSavedAt = epochMillis;
    }

    /**
     * @return number of shots fired by the human player
     */
    public long getHumanShotCount() {
        return history.stream().filter(shot -> shot.getShooter() == Turn.HUMAN).count();
    }

    /**
     * @return number of shots fired by the machine
     */
    public long getMachineShotCount() {
        return history.stream().filter(shot -> shot.getShooter() == Turn.MACHINE).count();
    }
}
