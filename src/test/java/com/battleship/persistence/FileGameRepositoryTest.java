package com.battleship.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.battleship.controller.GameController;
import com.battleship.model.Board;
import com.battleship.model.CellState;
import com.battleship.model.Coordinate;
import com.battleship.model.GameState;
import com.battleship.model.GameStatus;
import com.battleship.model.Ship;
import com.battleship.model.ShipType;
import com.battleship.model.ShotOutcome;
import com.battleship.model.strategy.RandomShotStrategy;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Unit tests for the automatic file persistence required by HU-5.
 */
class FileGameRepositoryTest {

    @TempDir
    Path directory;

    private FileGameRepository repository;

    @BeforeEach
    void setUp() {
        repository = new FileGameRepository(directory);
    }

    @Test
    void controllerSavesAutomaticallyAfterEveryShot() {
        GameController controller = controller();
        controller.createGame("Ana");
        controller.randomizeHumanFleet();
        controller.startBattle();

        assertTrue(Files.isRegularFile(repository.getStateFile()));
        assertEquals(0, repository.load().orElseThrow().getHistory().size());

        ShotOutcome first = controller.fireAt(waterOn(controller.getMachineBoard()));
        assertEquals(ShotOutcome.MISS, first);
        assertEquals(1, repository.load().orElseThrow().getHistory().size());

        controller.performMachineShot();
        assertEquals(2, repository.load().orElseThrow().getHistory().size());
    }

    @Test
    void saveAndLoadRestoreTheCompleteMatch() {
        GameController controller = controller();
        controller.createGame("Ana");
        controller.randomizeHumanFleet();
        controller.startBattle();
        Ship target = controller.getMachineBoard().getShips().get(0);
        controller.fireAt(target.getCells().get(0));
        controller.fireAt(waterOn(controller.getMachineBoard()));
        controller.performMachineShot();

        GameState original = controller.getState();
        GameController restored = controller();
        assertTrue(restored.loadLastGame());

        GameState loaded = restored.getState();
        assertEquals(original.getHumanPlayer().getNickname(), loaded.getHumanPlayer().getNickname());
        assertEquals(original.getStatus(), loaded.getStatus());
        assertEquals(original.getCurrentTurn(), loaded.getCurrentTurn());
        assertEquals(original.getHistory().size(), loaded.getHistory().size());
        assertEquals(original.getHumanPlayer().getShipsSunk(),
                loaded.getHumanPlayer().getShipsSunk());
        assertEquals(original.getMachinePlayer().getShipsSunk(),
                loaded.getMachinePlayer().getShipsSunk());
        assertSameCells(original.getHumanBoard(), loaded.getHumanBoard());
        assertSameCells(original.getMachineBoard(), loaded.getMachineBoard());
        assertTrue(loaded.getLastSavedAt() > 0);
    }

    @Test
    void flatFileKeepsNicknameAndSunkShipCounts() throws IOException {
        GameController controller = controller();
        controller.createGame("Ana");
        controller.randomizeHumanFleet();
        controller.startBattle();

        Ship target = controller.getMachineBoard().getShips().get(0);
        for (Coordinate coordinate : target.getCells()) {
            controller.fireAt(coordinate);
        }
        assertEquals(1, controller.getState().getHumanPlayer().getShipsSunk());

        String flat = Files.readString(repository.getSummaryFile(), StandardCharsets.UTF_8);
        assertTrue(flat.contains("jugador=Ana"));
        assertTrue(flat.contains("hundidos_jugador=1"));
        assertTrue(flat.contains("hundidos_maquina=0"));
        assertTrue(flat.contains("estado=IN_PROGRESS"));
    }

    @Test
    void summaryDescribesTheSavedMatch() {
        GameController controller = controller();
        controller.createGame("Ana");
        controller.randomizeHumanFleet();
        controller.startBattle();
        controller.fireAt(waterOn(controller.getMachineBoard()));

        SaveSummary summary = repository.summary().orElseThrow();
        assertEquals("Ana", summary.nickname());
        assertEquals(GameStatus.IN_PROGRESS, summary.status());
        assertEquals(1, summary.shots());
        assertTrue(summary.savedAt() > 0);
        assertFalse(summary.isFinished());
    }

    @Test
    void summaryIsEmptyWhenThereIsNoSave() {
        assertTrue(repository.summary().isEmpty());
        assertTrue(repository.load().isEmpty());
        assertFalse(repository.exists());
    }

    @Test
    void finishedGameProducesFinishedSummary() {
        GameController controller = controller();
        controller.createGame("Ana");
        controller.randomizeHumanFleet();
        controller.startBattle();

        Board machineBoard = controller.getState().getMachineBoard();
        for (Ship ship : machineBoard.getShips()) {
            for (Coordinate coordinate : ship.getCells()) {
                machineBoard.fireAt(coordinate);
            }
        }
        controller.getState().setStatus(GameStatus.HUMAN_WON);
        for (int index = 0; index < ShipType.totalShips(); index++) {
            controller.getState().getHumanPlayer().incrementShipsSunk();
        }
        repository.save(controller.getState());

        SaveSummary summary = repository.summary().orElseThrow();
        assertTrue(summary.isFinished());
        assertEquals(GameStatus.HUMAN_WON, summary.status());
        assertEquals(10, summary.totalSunkShips());
    }

    @Test
    void clearRemovesBothFiles() {
        GameController controller = controller();
        controller.createGame("Ana");
        assertTrue(repository.exists());

        repository.clear();

        assertFalse(repository.exists());
        assertFalse(Files.exists(repository.getSummaryFile()));
    }

    @Test
    void corruptFileRaisesPersistenceException() throws IOException {
        Files.createDirectories(directory);
        Files.writeString(repository.getStateFile(), "esto no es una partida");

        assertThrows(PersistenceException.class, repository::load);
    }

    @Test
    void controllerLoadsNothingWhenThereIsNoSave() {
        GameController controller = controller();

        assertFalse(controller.hasSavedGame());
        assertFalse(controller.loadLastGame());
        assertNull(controller.getState());
    }

    @Test
    void loadLastGameCanResumeThePlacementPhase() {
        GameController controller = controller();
        controller.createGame("Ana");

        GameController restored = controller();

        assertTrue(restored.hasSavedGame());
        assertTrue(restored.loadLastGame());
        assertEquals(GameStatus.SETUP, restored.getState().getStatus());
        assertEquals("Ana", restored.getNickname());
    }

    @Test
    void discardSavedGameForcesAFreshStart() {
        GameController controller = controller();
        controller.createGame("Ana");
        assertTrue(controller.hasSavedGame());

        controller.discardSavedGame();

        assertFalse(controller.hasSavedGame());
        assertFalse(controller.loadLastGame());
    }

    private GameController controller() {
        return new GameController(new RandomShotStrategy(), new Random(11), repository);
    }

    private static Coordinate waterOn(Board board) {
        for (int row = 0; row < Board.SIZE; row++) {
            for (int column = 0; column < Board.SIZE; column++) {
                if (board.getCellState(row, column) == CellState.EMPTY) {
                    return new Coordinate(row, column);
                }
            }
        }
        throw new IllegalStateException("There is no water left");
    }

    private static void assertSameCells(Board expected, Board actual) {
        for (int row = 0; row < Board.SIZE; row++) {
            for (int column = 0; column < Board.SIZE; column++) {
                assertEquals(expected.getCellState(row, column),
                        actual.getCellState(row, column),
                        "Cell " + row + "," + column);
            }
        }
    }
}
