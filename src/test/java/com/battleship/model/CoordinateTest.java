package com.battleship.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/**
 * Unit tests for coordinate parsing and notation.
 */
class CoordinateTest {

    @Test
    void notationIsParsedAndRendered() {
        Coordinate coordinate = Coordinate.fromNotation("J10");

        assertEquals(9, coordinate.getRow());
        assertEquals(9, coordinate.getColumn());
        assertEquals("J10", coordinate.toNotation());
    }

    @Test
    void invalidNotationIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> Coordinate.fromNotation("K1"));
        assertThrows(IllegalArgumentException.class, () -> Coordinate.fromNotation("A11"));
    }
}
