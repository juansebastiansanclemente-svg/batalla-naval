package com.battleship.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Random;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for random fleet placement.
 */
class RandomFleetPlacerTest {

    @Test
    void placesACompleteFleetWithoutOverlaps() {
        Board board = new Board();
        RandomFleetPlacer.placeFleet(board, new Random(42));

        assertEquals(ShipType.totalShips(), board.getShips().size());
        assertEquals(10, board.getShips().size());
        assertEquals(ShipType.totalOccupiedCells(), occupiedCells(board));
        assertEquals(20, occupiedCells(board));
    }

    private long occupiedCells(Board board) {
        long count = 0;
        for (int row = 0; row < Board.SIZE; row++) {
            for (int column = 0; column < Board.SIZE; column++) {
                if (board.getCellState(row, column) == CellState.SHIP) {
                    count++;
                }
            }
        }
        return count;
    }
}
