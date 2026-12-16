package com.battleship.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.battleship.model.strategy.HuntTargetShotStrategy;
import com.battleship.model.strategy.ShotStrategy;
import java.util.Random;
import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link HuntTargetShotStrategy} and fleet placement rules.
 *
 * @author Batalla Naval team
 */
class HuntTargetShotStrategyTest {

    @Test
    void choosesOrthogonalNeighborAfterAHit() {
        Board board = new Board();
        board.placeShip(ShipType.SUBMARINE, new Coordinate(4, 4), Orientation.HORIZONTAL);
        assertEquals(ShotOutcome.HIT, board.fireAt(new Coordinate(4, 4)));

        ShotStrategy strategy = new HuntTargetShotStrategy();
        Coordinate nextTarget = strategy.chooseTarget(board, new Random(42L));

        Set<Coordinate> expectedNeighbors = Set.of(
                new Coordinate(3, 4),
                new Coordinate(5, 4),
                new Coordinate(4, 3),
                new Coordinate(4, 5));
        assertNotNull(nextTarget);
        assertTrue(expectedNeighbors.contains(nextTarget));
    }

    @Test
    void neverRepeatsShotsAcrossFullBoard() {
        Board board = new Board();
        Random random = new Random(123L);
        RandomFleetPlacer.placeFleet(board, random);
        ShotStrategy strategy = new HuntTargetShotStrategy();

        for (int shot = 0; shot < Board.SIZE * Board.SIZE; shot++) {
            Coordinate target = strategy.chooseTarget(board, random);
            assertNotNull(target);
            ShotOutcome outcome = board.fireAt(target);
            assertTrue(outcome == ShotOutcome.MISS
                    || outcome == ShotOutcome.HIT
                    || outcome == ShotOutcome.SUNK);
        }

        assertNull(strategy.chooseTarget(board, random));
    }
}
