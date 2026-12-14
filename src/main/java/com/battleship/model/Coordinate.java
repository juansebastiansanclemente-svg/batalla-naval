package com.battleship.model;

import java.io.Serializable;
import java.util.Locale;
import java.util.Objects;

/**
 * Immutable coordinate on a battleship board.
 *
 * <p>Rows are stored using a zero-based index while player-facing notation uses
 * the classic one-based row and a column letter (for example {@code A1} or
 * {@code J10}).</p>
 *
 * @author Batalla Naval team
 */
public final class Coordinate implements Serializable, Comparable<Coordinate> {

    private static final long serialVersionUID = 1L;

    private final int row;
    private final int column;

    /**
     * Creates a coordinate.
     *
     * @param row    zero-based row index
     * @param column zero-based column index
     * @throws IllegalArgumentException if either index is outside the board
     */
    public Coordinate(int row, int column) {
        if (row < 0 || row >= Board.SIZE) {
            throw new IllegalArgumentException("Row must be between 0 and " + (Board.SIZE - 1));
        }
        if (column < 0 || column >= Board.SIZE) {
            throw new IllegalArgumentException("Column must be between 0 and " + (Board.SIZE - 1));
        }
        this.row = row;
        this.column = column;
    }

    /**
     * Factory method for a coordinate.
     *
     * @param row    zero-based row index
     * @param column zero-based column index
     * @return the coordinate
     */
    public static Coordinate of(int row, int column) {
        return new Coordinate(row, column);
    }

    /**
     * Parses a coordinate written as a column letter followed by a one-based
     * row, for example {@code C7}.
     *
     * @param notation coordinate notation
     * @return the parsed coordinate
     * @throws IllegalArgumentException if the notation is not valid
     */
    public static Coordinate fromNotation(String notation) {
        if (notation == null || notation.trim().length() < 2) {
            throw new IllegalArgumentException("Coordinate notation must look like A1");
        }
        String normalized = notation.trim().toUpperCase(Locale.ROOT);
        char columnChar = normalized.charAt(0);
        if (columnChar < 'A' || columnChar > 'J') {
            throw new IllegalArgumentException("Column letter must be between A and J");
        }
        int row;
        try {
            row = Integer.parseInt(normalized.substring(1));
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Row must be a number between 1 and 10", exception);
        }
        if (row < 1 || row > Board.SIZE) {
            throw new IllegalArgumentException("Row must be a number between 1 and 10");
        }
        return new Coordinate(row - 1, columnChar - 'A');
    }

    /**
     * @return zero-based row index
     */
    public int getRow() {
        return row;
    }

    /**
     * @return zero-based column index
     */
    public int getColumn() {
        return column;
    }

    /**
     * @return the letter that identifies the column, from {@code A} to {@code J}
     */
    public String getColumnLabel() {
        return String.valueOf((char) ('A' + column));
    }

    /**
     * @return player-facing notation such as {@code A1}
     */
    public String toNotation() {
        return getColumnLabel() + (row + 1);
    }

    @Override
    public int compareTo(Coordinate other) {
        int rowComparison = Integer.compare(row, other.row);
        return rowComparison != 0 ? rowComparison : Integer.compare(column, other.column);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Coordinate)) {
            return false;
        }
        Coordinate that = (Coordinate) other;
        return row == that.row && column == that.column;
    }

    @Override
    public int hashCode() {
        return Objects.hash(row, column);
    }

    @Override
    public String toString() {
        return toNotation();
    }
}
