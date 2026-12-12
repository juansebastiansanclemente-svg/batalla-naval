package com.battleship.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.battleship.model.Board;
import com.battleship.model.CellState;
import com.battleship.model.Coordinate;
import com.battleship.model.GameState;
import com.battleship.model.GameStatus;
import com.battleship.model.Ship;
import com.battleship.model.ShipType;
import com.battleship.model.ShotOutcome;
import com.battleship.model.Turn;
import com.battleship.model.strategy.RandomShotStrategy;
import java.util.Random;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for the game controller.
 */
class GameControllerTest {

    private GameController controller;

    @BeforeEach
    void setUp() {
        controller = new GameController(new RandomShotStrategy(), new Random(7));
    }

    @Test
    void newGameStartsInSetupWithMachineFleetReady() {
        GameState state = controller.createGame("  Ana  ");

        assertEquals(GameStatus.SETUP, state.getStatus());
        assertEquals("Ana", state.getHumanPlayer().getNickname());
        assertEquals(0, state.getHumanBoard().getShips().size());
        assertEquals(ShipType.totalShips(), state.getMachineBoard().getShips().size());
        assertFalse(controller.canStartBattle());
    }

    @Test
    void battleOnlyStartsWithACompleteFleet() {
        controller.createGame("Ana");
        controller.randomizeHumanFleet();

        assertTrue(controller.isHumanFleetComplete());
        assertTrue(controller.canStartBattle());
        assertTrue(controller.startBattle());
        assertEquals(GameStatus.IN_PROGRESS, controller.getState().getStatus());
        assertTrue(controller.canHumanFire());
    }

    @Test
    void opponentBoardIsOnlyAvailableDuringSetup() {
        controller.createGame("Ana");

        assertEquals(ShipType.totalShips(), controller.previewMachineBoard().getShips().size());

        controller.randomizeHumanFleet();
        controller.startBattle();

        assertThrows(IllegalStateException.class, () -> controller.previewMachineBoard());
    }

    @Test
    void hittingAShipKeepsTheTurn() {
        controller.createGame("Ana");
        controller.randomizeHumanFleet();
        controller.startBattle();

        Ship target = controller.getMachineBoard().getShips().get(0);
        Coordinate coordinate = target.getCells().get(0);
        ShotOutcome outcome = controller.fireAt(coordinate);

        assertTrue(outcome.isHitOrSunk());
        assertEquals(Turn.HUMAN, controller.getState().getCurrentTurn());
    }

    @Test
    void missingChangesTheTurnToTheMachine() {
        controller.createGame("Ana");
        controller.randomizeHumanFleet();
        controller.startBattle();

        Coordinate water = findWater(controller.getMachineBoard());
        assertEquals(ShotOutcome.MISS, controller.fireAt(water));
        assertEquals(Turn.MACHINE, controller.getState().getCurrentTurn());
        assertFalse(controller.canHumanFire());
    }

    @Test
    void machineFiresAndReturnsTheTurnAfterAMissOrKeepsItAfterAHit() {
        controller.createGame("Ana");
        controller.randomizeHumanFleet();
        controller.startBattle();
        controller.fireAt(findWater(controller.getMachineBoard()));

        var record = controller.performMachineShot();

        assertNotNull(record);
        assertEquals(Turn.MACHINE, record.getShooter());
        if (record.getOutcome().isHitOrSunk()) {
            assertEquals(Turn.MACHINE, controller.getState().getCurrentTurn());
        } else {
            assertEquals(Turn.HUMAN, controller.getState().getCurrentTurn());
        }
    }

    private Coordinate findWater(Board board) {
        for (int row = 0; row < Board.SIZE; row++) {
            for (int column = 0; column < Board.SIZE; column++) {
                if (board.getCellState(row, column) == CellState.EMPTY) {
                    return new Coordinate(row, column);
                }
            }
        }
        throw new IllegalStateException("There is no water left");
    }
}
