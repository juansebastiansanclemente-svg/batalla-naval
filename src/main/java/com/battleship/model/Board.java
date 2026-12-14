package com.battleship.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * A battleship board with ten rows and ten columns.
 *
 * <p>The board stores the state of every cell and the ships that have been
 * placed on it. It is the main source of truth for rendering and for applying
 * shots.</p>
 *
 * @author Batalla Naval team
 */
public final class Board implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Number of rows and columns of the board. */
    public static final int SIZE = 10;

    private final CellState[][] cells;
    private final List<Ship> ships;

    /**
     * Creates an empty board.
     */
    public Board() {
        this.cells = new CellState[SIZE][SIZE];
        this.ships = new ArrayList<>();
        for (int row = 0; row < SIZE; row++) {
            for (int column = 0; column < SIZE; column++) {
                cells[row][column] = CellState.EMPTY;
            }
        }
    }

    /**
     * Places a new ship.
     *
     * @param type        ship type
     * @param origin      first cell of the ship
     * @param orientation direction in which the ship grows
     * @return the placed ship
     * @throws InvalidPlacementException if the ship leaves the board or overlaps another ship
     */
    public Ship placeShip(ShipType type, Coordinate origin, Orientation orientation) {
        Ship ship = ShipFactory.createShip(type, origin, orientation);
        for (Coordinate coordinate : ship.getCells()) {
            if (cells[coordinate.getRow()][coordinate.getColumn()] != CellState.EMPTY) {
                throw new InvalidPlacementException(
                        "La casilla " + coordinate.toNotation() + " ya está ocupada");
            }
        }
        for (Coordinate coordinate : ship.getCells()) {
            cells[coordinate.getRow()][coordinate.getColumn()] = CellState.SHIP;
        }
        ships.add(ship);
        return ship;
    }

    /**
     * Removes a ship and clears its cells.
     *
     * @param ship ship to remove
     * @return {@code true} if the ship belonged to the board
     */
    public boolean removeShip(Ship ship) {
        if (!ships.remove(ship)) {
            return false;
        }
        for (Coordinate coordinate : ship.getCells()) {
            cells[coordinate.getRow()][coordinate.getColumn()] = CellState.EMPTY;
        }
        return true;
    }

    /**
     * Finds the ship that occupies a cell.
     *
     * @param coordinate coordinate to inspect
     * @return the ship, or an empty optional when the cell is water
     */
    public Optional<Ship> getShipAt(Coordinate coordinate) {
        for (Ship ship : ships) {
            if (ship.occupies(coordinate)) {
                return Optional.of(ship);
            }
        }
        return Optional.empty();
    }

    /**
     * Fires at a cell, updating the board state.
     *
     * @param target target coordinate
     * @return result of the shot
     */
    public ShotOutcome fireAt(Coordinate target) {
        if (target == null
                || target.getRow() < 0 || target.getRow() >= SIZE
                || target.getColumn() < 0 || target.getColumn() >= SIZE) {
            return ShotOutcome.INVALID;
        }
        CellState current = cells[target.getRow()][target.getColumn()];
        if (current.isShot()) {
            return ShotOutcome.ALREADY_SHOT;
        }
        Optional<Ship> shipAtTarget = getShipAt(target);
        if (shipAtTarget.isEmpty()) {
            cells[target.getRow()][target.getColumn()] = CellState.MISS;
            return ShotOutcome.MISS;
        }
        Ship ship = shipAtTarget.get();
        boolean sunkNow = ship.registerHit(target);
        if (sunkNow) {
            for (Coordinate coordinate : ship.getCells()) {
                cells[coordinate.getRow()][coordinate.getColumn()] = CellState.SUNK;
            }
            return ShotOutcome.SUNK;
        }
        cells[target.getRow()][target.getColumn()] = CellState.HIT;
        return ShotOutcome.HIT;
    }
    /**
     * Fires at a cell and throws a checked exception if the target is invalid
     * or has already been shot.
     *
     * @param target target coordinate
     * @return result of a valid shot ({@link ShotOutcome#MISS}, {@link ShotOutcome#HIT}, or {@link ShotOutcome#SUNK})
     * @throws InvalidShotException if the coordinate is outside the board or was already targeted
     */
    public ShotOutcome fireAtStrict(Coordinate target) throws InvalidShotException {
        ShotOutcome outcome = fireAt(target);
        if (outcome == ShotOutcome.INVALID) {
            throw new InvalidShotException("Coordenada de disparo inválida: " + target);
        }
        if (outcome == ShotOutcome.ALREADY_SHOT) {
            throw new InvalidShotException("La casilla " + target.toNotation() + " ya fue disparada");
        }
        return outcome;
    }

    /**
     * @param coordinate coordinate to inspect
     * @return the state of the cell
     */
    public CellState getCellState(Coordinate coordinate) {
        return cells[coordinate.getRow()][coordinate.getColumn()];
    }

    /**
     * Convenience method used by the view.
     *
     * @param row    zero-based row
     * @param column zero-based column
     * @return the state of the cell
     */
    public CellState getCellState(int row, int column) {
        return cells[row][column];
    }

    /**
     * @return immutable list of placed ships
     */
    public List<Ship> getShips() {
        return Collections.unmodifiableList(ships);
    }

    /**
     * @return number of ships that have been completely destroyed
     */
    public long getSunkShipCount() {
        return ships.stream().filter(Ship::isSunk).count();
    }

    /**
     * @return number of ships that are still afloat
     */
    public long getRemainingShipCount() {
        return ships.stream().filter(ship -> !ship.isSunk()).count();
    }

    /**
     * @return {@code true} when every ship on the board has been sunk
     */
    public boolean allShipsSunk() {
        return !ships.isEmpty() && ships.stream().allMatch(Ship::isSunk);
    }

    /**
     * @return number of cells that have already been targeted
     */
    public long getShotCount() {
        long count = 0;
        for (int row = 0; row < SIZE; row++) {
            for (int column = 0; column < SIZE; column++) {
                if (cells[row][column].isShot()) {
                    count++;
                }
            }
        }
        return count;
    }
}
