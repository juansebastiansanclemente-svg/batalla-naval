package com.battleship.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Unit tests for the board rules.
 */
class BoardTest {

    @Test
    void placeShipOccupiesEveryCell() {
        Board board = new Board();
        Ship ship = board.placeShip(ShipType.CARRIER, Coordinate.fromNotation("A1"), Orientation.HORIZONTAL);

        assertEquals(4, ship.getCells().size());
        assertEquals(CellState.SHIP, board.getCellState(0, 0));
        assertEquals(CellState.SHIP, board.getCellState(0, 3));
        assertEquals(CellState.EMPTY, board.getCellState(0, 4));
    }

    @Test
    void shipCannotLeaveTheBoard() {
        Board board = new Board();

        assertThrows(InvalidPlacementException.class,
                () -> board.placeShip(ShipType.CARRIER, Coordinate.fromNotation("H1"), Orientation.HORIZONTAL));
    }

    @Test
    void shipsCannotOverlap() {
        Board board = new Board();
        board.placeShip(ShipType.DESTROYER, Coordinate.fromNotation("A1"), Orientation.HORIZONTAL);

        assertThrows(InvalidPlacementException.class,
                () -> board.placeShip(ShipType.DESTROYER, Coordinate.fromNotation("B1"), Orientation.HORIZONTAL));
    }

    @Test
    void missMarksWater() {
        Board board = new Board();
        board.placeShip(ShipType.FRIGATE, Coordinate.fromNotation("A1"), Orientation.HORIZONTAL);

        assertEquals(ShotOutcome.MISS, board.fireAt(Coordinate.fromNotation("B2")));
        assertEquals(CellState.MISS, board.getCellState(Coordinate.fromNotation("B2")));
    }

    @Test
    void hitAndSunkUpdateTheBoard() {
        Board board = new Board();
        board.placeShip(ShipType.DESTROYER, Coordinate.fromNotation("C3"), Orientation.VERTICAL);

        assertEquals(ShotOutcome.HIT, board.fireAt(Coordinate.fromNotation("C3")));
        assertEquals(CellState.HIT, board.getCellState(Coordinate.fromNotation("C3")));
        assertEquals(ShotOutcome.SUNK, board.fireAt(Coordinate.fromNotation("C4")));

        assertEquals(CellState.SUNK, board.getCellState(Coordinate.fromNotation("C3")));
        assertEquals(CellState.SUNK, board.getCellState(Coordinate.fromNotation("C4")));
        assertTrue(board.allShipsSunk());
    }

    @Test
    void sameCellCannotBeShotTwice() {
        Board board = new Board();
        board.fireAt(Coordinate.fromNotation("A1"));

        assertEquals(ShotOutcome.ALREADY_SHOT, board.fireAt(Coordinate.fromNotation("A1")));
    }

    @Test
    void removingShipClearsItsCells() {
        Board board = new Board();
        Ship ship = board.placeShip(ShipType.SUBMARINE, Coordinate.fromNotation("A1"), Orientation.HORIZONTAL);

        assertTrue(board.removeShip(ship));
        assertEquals(CellState.EMPTY, board.getCellState(0, 0));
        assertFalse(board.getShipAt(Coordinate.fromNotation("A1")).isPresent());
    }
}
