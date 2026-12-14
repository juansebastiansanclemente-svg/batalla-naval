package com.battleship.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * A ship placed on the board.
 *
 * <p>A ship knows its origin, orientation, occupied cells and the cells that
 * have been hit. A ship is sunk as soon as every one of its cells has been
 * hit.</p>
 *
 * @author Batalla Naval team
 */
public final class Ship implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String id;
    private final ShipType type;
    private final Coordinate origin;
    private final Orientation orientation;
    private final List<Coordinate> cells;
    private final Set<Coordinate> hits;

    /**
     * Creates a ship and calculates every cell it occupies.
     *
     * @param type        ship type
     * @param origin      first cell of the ship
     * @param orientation direction in which the ship grows
     * @throws InvalidPlacementException if the ship leaves the board
     */
    public Ship(ShipType type, Coordinate origin, Orientation orientation) {
        this.type = Objects.requireNonNull(type, "type");
        this.origin = Objects.requireNonNull(origin, "origin");
        this.orientation = Objects.requireNonNull(orientation, "orientation");
        this.cells = Collections.unmodifiableList(calculateCells(type, origin, orientation));
        this.hits = new LinkedHashSet<>();
        this.id = type.name() + "-" + origin.toNotation() + "-" + orientation.name();
    }

    private static List<Coordinate> calculateCells(ShipType type, Coordinate origin, Orientation orientation) {
        List<Coordinate> result = new ArrayList<>();
        int row = origin.getRow();
        int column = origin.getColumn();
        for (int index = 0; index < type.getSize(); index++) {
            int currentRow = row + (orientation == Orientation.VERTICAL ? index : 0);
            int currentColumn = column + (orientation == Orientation.HORIZONTAL ? index : 0);
            if (currentRow >= Board.SIZE || currentColumn >= Board.SIZE) {
                throw new InvalidPlacementException(
                        "El " + type.getDisplayName() + " no cabe en el tablero desde " + origin.toNotation());
            }
            result.add(new Coordinate(currentRow, currentColumn));
        }
        return result;
    }

    /**
     * @return unique identifier of this ship
     */
    public String getId() {
        return id;
    }

    /**
     * @return ship type
     */
    public ShipType getType() {
        return type;
    }

    /**
     * @return first cell of the ship
     */
    public Coordinate getOrigin() {
        return origin;
    }

    /**
     * @return ship orientation
     */
    public Orientation getOrientation() {
        return orientation;
    }

    /**
     * @return immutable list of occupied cells, from bow to stern
     */
    public List<Coordinate> getCells() {
        return cells;
    }

    /**
     * @return number of cells that have been hit
     */
    public int getHitCount() {
        return hits.size();
    }

    /**
     * @return number of cells that remain intact
     */
    public int getRemainingCells() {
        return type.getSize() - hits.size();
    }

    /**
     * @return {@code true} when every cell has been hit
     */
    public boolean isSunk() {
        return hits.size() >= type.getSize();
    }

    /**
     * Tests whether the ship occupies a cell.
     *
     * @param coordinate coordinate to test
     * @return {@code true} if the ship occupies the coordinate
     */
    public boolean occupies(Coordinate coordinate) {
        return cells.contains(coordinate);
    }

    /**
     * Tests whether a cell of this ship has been hit.
     *
     * @param coordinate coordinate to test
     * @return {@code true} if the coordinate belongs to the ship and was hit
     */
    public boolean isHitAt(Coordinate coordinate) {
        return hits.contains(coordinate);
    }

    /**
     * Registers a hit on one of the ship cells.
     *
     * @param coordinate hit coordinate
     * @return {@code true} if this hit sank the ship
     * @throws IllegalArgumentException if the coordinate is not part of the ship
     */
    public boolean registerHit(Coordinate coordinate) {
        if (!occupies(coordinate)) {
            throw new IllegalArgumentException("The coordinate " + coordinate + " does not belong to the ship");
        }
        hits.add(coordinate);
        return isSunk();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Ship)) {
            return false;
        }
        return id.equals(((Ship) other).id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return type.getDisplayName() + " en " + origin.toNotation() + " (" + orientation.getDisplayName() + ")";
    }
}
