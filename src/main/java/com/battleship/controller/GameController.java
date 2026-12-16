package com.battleship.controller;

import com.battleship.model.Board;
import com.battleship.model.Coordinate;
import com.battleship.model.GameState;
import com.battleship.model.GameStatus;
import com.battleship.model.InvalidPlacementException;
import com.battleship.model.Orientation;
import com.battleship.model.Player;
import com.battleship.model.RandomFleetPlacer;
import com.battleship.model.Ship;
import com.battleship.model.ShipType;
import com.battleship.model.ShotOutcome;
import com.battleship.model.ShotRecord;
import com.battleship.model.Turn;
import com.battleship.model.strategy.HuntTargetShotStrategy;
import com.battleship.model.strategy.ShotStrategy;
import com.battleship.persistence.GameRepository;
import com.battleship.persistence.PersistenceException;
import com.battleship.persistence.SaveSummary;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;

/**
 * Coordinates the rules of a battleship match.
 *
 * <p>The controller is the bridge between the view and the model. It creates
 * games, validates fleet placement, applies shots, switches turns, drives the
 * machine strategy and notifies listeners. It has no JavaFX dependencies so it
 * can be unit tested.</p>
 *
 * @author Batalla Naval team
 */
public final class GameController {

    private final List<GameListener> listeners = new ArrayList<>();
    private final ShotStrategy machineStrategy;
    private final Random random;
    private final GameRepository repository;
    private GameState state;

    /**
     * Creates a controller with a hunt-and-target machine strategy and no persistence.
     *
     * <p>This constructor is intended for unit tests and for tools that do not
     * need to touch the file system.</p>
     */
    public GameController() {
        this(new HuntTargetShotStrategy(), new Random(), null);
    }

    /**
     * Creates a controller that automatically saves every change.
     *
     * @param repository storage used by the automatic save
     */
    public GameController(GameRepository repository) {
        this(new HuntTargetShotStrategy(), new Random(), repository);
    }

    /**
     * Creates a controller with custom dependencies. Useful for deterministic
     * tests.
     *
     * @param machineStrategy strategy used by the machine
     * @param random          source of randomness
     */
    public GameController(ShotStrategy machineStrategy, Random random) {
        this(machineStrategy, random, null);
    }

    /**
     * Creates a controller with custom dependencies and storage.
     *
     * @param machineStrategy strategy used by the machine
     * @param random          source of randomness
     * @param repository      storage used by the automatic save, may be {@code null}
     */
    public GameController(ShotStrategy machineStrategy, Random random, GameRepository repository) {
        this.machineStrategy = Objects.requireNonNull(machineStrategy, "machineStrategy");
        this.random = Objects.requireNonNull(random, "random");
        this.repository = repository;
    }

    /**
     * Registers a listener.
     *
     * @param listener listener to register
     */
    public void addListener(GameListener listener) {
        listeners.add(Objects.requireNonNull(listener, "listener"));
    }

    /**
     * Removes a listener.
     *
     * @param listener listener to remove
     */
    public void removeListener(GameListener listener) {
        listeners.remove(listener);
    }

    /**
     * Creates a new match and places the machine fleet at random. The human
     * board is left empty so the player can place the fleet.
     *
     * @param nickname human player nickname
     * @return the new state
     */
    public GameState createGame(String nickname) {
        Player human = new Player(nickname);
        Player machine = new Player("Máquina");
        Board humanBoard = new Board();
        Board machineBoard = new Board();
        RandomFleetPlacer.placeFleet(machineBoard, random);
        state = new GameState(human, machine, humanBoard, machineBoard);
        notifyMessage("Coloca tu flota de 10 barcos para comenzar.", MessageTone.INFO);
        notifyStateChanged();
        return state;
    }

    /**
     * Returns the machine board for the verification preview required by HU-3.
     *
     * <p>The preview is only allowed during the setup phase. Once the battle
     * starts the method rejects every call, so the enemy fleet cannot be
     * revealed during normal play.</p>
     *
     * @return machine board, intended to be read only
     * @throws IllegalStateException if there is no game or the battle already started
     */
    public Board previewMachineBoard() {
        if (state == null) {
            throw new IllegalStateException("Todavía no hay una partida iniciada.");
        }
        if (state.getStatus() != GameStatus.SETUP) {
            throw new IllegalStateException(
                    "El tablero enemigo solo puede consultarse antes de iniciar la partida.");
        }
        return state.getMachineBoard();
    }

    /**
     * Loads an existing state. Used by the persistence layer.
     *
     * @param loadedState restored state
     */
    public void loadGame(GameState loadedState) {
        state = Objects.requireNonNull(loadedState, "loadedState");
        notifyMessage("Partida cargada. Continúa donde la dejaste.", MessageTone.INFO);
        notifyListenersState();
    }

    /**
     * Loads the last automatic save, if any.
     *
     * @return {@code true} when a saved match was restored
     * @throws PersistenceException if the save exists but cannot be read
     */
    public boolean loadLastGame() {
        if (repository == null) {
            return false;
        }
        Optional<GameState> loaded = repository.load();
        if (loaded.isEmpty()) {
            return false;
        }
        loadGame(loaded.get());
        return true;
    }

    /**
     * @return {@code true} when an automatic save is available
     */
    public boolean hasSavedGame() {
        return repository != null && repository.exists();
    }

    /**
     * Reads the summary of the last automatic save.
     *
     * @return summary of the saved match, or an empty optional when there is no save
     * @throws PersistenceException if the save exists but cannot be read
     */
    public Optional<SaveSummary> getSavedGameSummary() {
        return repository == null ? Optional.empty() : repository.summary();
    }

    /**
     * Deletes the current automatic save.
     *
     * <p>A storage failure is reported to the player but does not interrupt the
     * start-up flow.</p>
     */
    public void discardSavedGame() {
        if (repository == null) {
            return;
        }
        try {
            repository.clear();
        } catch (PersistenceException exception) {
            notifyMessage("No se pudo borrar la partida guardada: " + exception.getMessage(),
                    MessageTone.WARNING);
        }
    }

    /**
     * @return current game state, or {@code null} before a game is created
     */
    public GameState getState() {
        return state;
    }

    /**
     * @return {@code true} when a game state exists
     */
    public boolean hasGame() {
        return state != null;
    }

    /**
     * @return human board, or {@code null} before a game is created
     */
    public Board getHumanBoard() {
        return state == null ? null : state.getHumanBoard();
    }

    /**
     * @return machine board, or {@code null} before a game is created
     */
    public Board getMachineBoard() {
        return state == null ? null : state.getMachineBoard();
    }

    /**
     * @return human player nickname, or an empty string before a game is created
     */
    public String getNickname() {
        return state == null ? "" : state.getHumanPlayer().getNickname();
    }

    /**
     * Places a human ship during the setup phase.
     *
     * @param type        ship type
     * @param origin      first cell
     * @param orientation ship orientation
     * @return placed ship
     * @throws IllegalStateException     if the game is not in setup
     * @throws InvalidPlacementException if the position is not valid
     */
    public Ship placeHumanShip(ShipType type, Coordinate origin, Orientation orientation) {
        requireSetup();
        Ship ship = state.getHumanBoard().placeShip(type, origin, orientation);
        notifyMessage(type.getDisplayName() + " colocado en " + origin.toNotation() + ".", MessageTone.INFO);
        notifyStateChanged();
        return ship;
    }

    /**
     * Removes the human ship that occupies a cell, if any.
     *
     * @param coordinate cell to inspect
     * @return {@code true} if a ship was removed
     */
    public boolean removeHumanShipAt(Coordinate coordinate) {
        requireSetup();
        Board board = state.getHumanBoard();
        Optional<Ship> ship = board.getShipAt(coordinate);
        if (ship.isEmpty()) {
            return false;
        }
        board.removeShip(ship.get());
        notifyMessage("Barco retirado de " + coordinate.toNotation() + ".", MessageTone.INFO);
        notifyStateChanged();
        return true;
    }

    /**
     * Removes the last placed human ship.
     *
     * @return {@code true} if a ship was removed
     */
    public boolean removeLastHumanShip() {
        requireSetup();
        List<Ship> ships = state.getHumanBoard().getShips();
        if (ships.isEmpty()) {
            return false;
        }
        Ship last = ships.get(ships.size() - 1);
        state.getHumanBoard().removeShip(last);
        notifyMessage("Se retiró " + last.getType().getDisplayName() + ".", MessageTone.INFO);
        notifyStateChanged();
        return true;
    }

    /**
     * Clears every human ship.
     */
    public void clearHumanFleet() {
        requireSetup();
        List<Ship> copy = new ArrayList<>(state.getHumanBoard().getShips());
        for (Ship ship : copy) {
            state.getHumanBoard().removeShip(ship);
        }
        notifyMessage("Flota borrada. Vuelve a colocar tus barcos.", MessageTone.INFO);
        notifyStateChanged();
    }

    /**
     * Places the human fleet randomly.
     */
    public void randomizeHumanFleet() {
        requireSetup();
        Board board = state.getHumanBoard();
        List<Ship> copy = new ArrayList<>(board.getShips());
        for (Ship ship : copy) {
            board.removeShip(ship);
        }
        RandomFleetPlacer.placeFleet(board, random);
        notifyMessage("Flota colocada al azar.", MessageTone.SUCCESS);
        notifyStateChanged();
    }

    /**
     * @return number of ships of a type that have already been placed by the
     *         human player
     */
    public long getPlacedCount(ShipType type) {
        if (state == null) {
            return 0;
        }
        return state.getHumanBoard().getShips().stream()
                .filter(ship -> ship.getType() == type)
                .count();
    }

    /**
     * @return map with how many ships of each type are still waiting to be placed
     */
    public Map<ShipType, Integer> getRemainingFleet() {
        Map<ShipType, Integer> remaining = new EnumMap<>(ShipType.class);
        for (ShipType type : ShipType.values()) {
            remaining.put(type, (int) (type.getQuantity() - getPlacedCount(type)));
        }
        return Collections.unmodifiableMap(remaining);
    }

    /**
     * @return {@code true} when the human fleet has exactly the required ships
     */
    public boolean isHumanFleetComplete() {
        if (state == null) {
            return false;
        }
        for (ShipType type : ShipType.values()) {
            if (getPlacedCount(type) != type.getQuantity()) {
                return false;
            }
        }
        return true;
    }

    /**
     * @return {@code true} when the human fleet is complete and the match is in setup
     */
    public boolean canStartBattle() {
        return state != null && state.getStatus() == GameStatus.SETUP && isHumanFleetComplete();
    }

    /**
     * Finishes the setup phase and starts the match.
     *
     * @return {@code true} if the battle started
     */
    public boolean startBattle() {
        if (!canStartBattle()) {
            notifyMessage("Debes colocar todos los barcos antes de comenzar.", MessageTone.WARNING);
            return false;
        }
        state.setStatus(GameStatus.IN_PROGRESS);
        state.setCurrentTurn(Turn.HUMAN);
        notifyMessage("¡Comienza la batalla! Dispara sobre el tablero enemigo.", MessageTone.SUCCESS);
        notifyStateChanged();
        return true;
    }

    /**
     * @return {@code true} when the human player is allowed to fire
     */
    public boolean canHumanFire() {
        return state != null
                && state.getStatus().isInProgress()
                && state.getCurrentTurn() == Turn.HUMAN;
    }

    /**
     * @return {@code true} when the machine must play
     */
    public boolean isMachineTurn() {
        return state != null
                && state.getStatus().isInProgress()
                && state.getCurrentTurn() == Turn.MACHINE;
    }

    /**
     * Fires at the machine board.
     *
     * @param target target coordinate
     * @return outcome of the shot
     */
    public ShotOutcome fireAt(Coordinate target) {
        if (!canHumanFire()) {
            notifyMessage("Espera tu turno para disparar.", MessageTone.WARNING);
            return ShotOutcome.INVALID;
        }
        ShotOutcome outcome = state.getMachineBoard().fireAt(target);
        if (outcome == ShotOutcome.ALREADY_SHOT) {
            notifyMessage("La casilla " + target.toNotation() + " ya fue disparada.", MessageTone.WARNING);
            return outcome;
        }
        if (outcome == ShotOutcome.INVALID) {
            notifyMessage("Disparo fuera del tablero.", MessageTone.WARNING);
            return outcome;
        }

        state.addShot(new ShotRecord(Turn.HUMAN, target, outcome));
        if (outcome == ShotOutcome.SUNK) {
            state.getHumanPlayer().incrementShipsSunk();
        }

        if (state.getMachineBoard().allShipsSunk()) {
            state.setStatus(GameStatus.HUMAN_WON);
            state.setCurrentTurn(Turn.HUMAN);
            notifyMessage("¡Hundiste toda la flota enemiga! Ganaste la partida.", MessageTone.SUCCESS);
            notifyStateChanged();
            notifyGameFinished();
            return outcome;
        }

        if (outcome == ShotOutcome.MISS) {
            state.setCurrentTurn(Turn.MACHINE);
            notifyMessage("Agua en " + target.toNotation() + ". La máquina dispara ahora.", MessageTone.DANGER);
        } else if (outcome == ShotOutcome.HIT) {
            notifyMessage("¡Tocado en " + target.toNotation() + "! Vuelve a disparar.", MessageTone.SUCCESS);
        } else {
            notifyMessage("¡Hundido en " + target.toNotation() + "! Vuelve a disparar.", MessageTone.SUCCESS);
        }
        notifyStateChanged();
        return outcome;
    }

    /**
     * Performs one shot of the machine. When the shot is a hit the machine keeps
     * the turn; after a miss the turn returns to the human player.
     *
     * @return the shot record, or {@code null} when it is not the machine's turn
     */
    public ShotRecord performMachineShot() {
        if (!isMachineTurn()) {
            return null;
        }
        Coordinate target = machineStrategy.chooseTarget(state.getHumanBoard(), random);
        if (target == null) {
            return null;
        }
        ShotOutcome outcome = state.getHumanBoard().fireAt(target);
        ShotRecord record = new ShotRecord(Turn.MACHINE, target, outcome);
        state.addShot(record);

        if (outcome == ShotOutcome.SUNK) {
            state.getMachinePlayer().incrementShipsSunk();
        }

        if (state.getHumanBoard().allShipsSunk()) {
            state.setStatus(GameStatus.MACHINE_WON);
            state.setCurrentTurn(Turn.MACHINE);
            notifyMessage("La máquina hundió tu flota en " + target.toNotation() + ".", MessageTone.DANGER);
            notifyStateChanged();
            notifyGameFinished();
            return record;
        }

        if (outcome == ShotOutcome.MISS) {
            state.setCurrentTurn(Turn.HUMAN);
            notifyMessage("La máquina disparó en " + target.toNotation() + ": agua. ¡Tu turno!", MessageTone.INFO);
        } else if (outcome == ShotOutcome.HIT) {
            notifyMessage("La máquina te dio en " + target.toNotation() + ". Vuelve a disparar.", MessageTone.DANGER);
        } else {
            notifyMessage("La máquina hundió un barco en " + target.toNotation() + ".", MessageTone.DANGER);
        }
        notifyStateChanged();
        return record;
    }

    /**
     * @return immutable copy of the shot history
     */
    public List<ShotRecord> getHistory() {
        return state == null ? List.of() : state.getHistory();
    }

    private void requireSetup() {
        if (state == null || state.getStatus() != GameStatus.SETUP) {
            throw new IllegalStateException("The fleet can only be modified during the setup phase");
        }
    }

    private void notifyStateChanged() {
        autoSave();
        notifyListenersState();
    }

    private void notifyListenersState() {
        for (GameListener listener : new ArrayList<>(listeners)) {
            listener.onStateChanged(state);
        }
    }

    /**
     * Persists the current state after every relevant change.
     *
     * <p>HU-5 requires an automatic save after each human and machine move. The
     * method is also called after fleet placement so a save always describes the
     * complete match. A storage failure is reported to the player but never
     * interrupts the game.</p>
     */
    private void autoSave() {
        if (repository == null || state == null) {
            return;
        }
        try {
            repository.save(state);
        } catch (PersistenceException exception) {
            notifyMessage("No se pudo guardar la partida: " + exception.getMessage(),
                    MessageTone.WARNING);
        }
    }

    private void notifyMessage(String message, MessageTone tone) {
        for (GameListener listener : new ArrayList<>(listeners)) {
            listener.onMessage(message, tone);
        }
    }

    private void notifyGameFinished() {
        for (GameListener listener : new ArrayList<>(listeners)) {
            listener.onGameFinished(state);
        }
    }
}
