package com.battleship.persistence;

import com.battleship.model.GameState;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

/**
 * File-based implementation of {@link GameRepository}.
 *
 * <p>Every save produces two files inside a directory (by default
 * {@code saves/}):</p>
 * <ul>
 *     <li>{@code partida.ser}: serialized {@link GameState} with both boards,
 *     the turn, the status and the shot history.</li>
 *     <li>{@code partida.txt}: flat, human-readable summary with the nickname
 *     and the sunk-ship counters required by the assignment.</li>
 * </ul>
 *
 * <p>The serialized file is written to a temporary file first and then moved,
 * so an interruption cannot leave a half-written save. The text file is
 * regenerated on every save as well.</p>
 *
 * <p>This class also plays the role of an object <strong>Adapter</strong>
 * (structural pattern): it adapts the low-level file and serialization API to
 * the domain interface {@link GameRepository}, so the controller never depends
 * on {@code java.nio} or {@code ObjectOutputStream}.</p>
 *
 * @author Batalla Naval team
 */
public final class FileGameRepository implements GameRepository {

    /** Default folder used by the game. */
    public static final String DEFAULT_DIRECTORY = "saves";

    /** Name of the serialized state file. */
    public static final String STATE_FILE = "partida.ser";

    /** Name of the flat summary file. */
    public static final String SUMMARY_FILE = "partida.txt";

    private final Path directory;
    private final Path stateFile;
    private final Path summaryFile;

    /**
     * Creates a repository that writes to {@value #DEFAULT_DIRECTORY}.
     */
    public FileGameRepository() {
        this(Path.of(DEFAULT_DIRECTORY));
    }

    /**
     * Creates a repository that writes to a custom directory.
     *
     * @param directory folder where the save files are stored
     */
    public FileGameRepository(Path directory) {
        this.directory = Objects.requireNonNull(directory, "directory").toAbsolutePath();
        this.stateFile = this.directory.resolve(STATE_FILE);
        this.summaryFile = this.directory.resolve(SUMMARY_FILE);
    }

    /**
     * @return folder where the save files are stored
     */
    public Path getDirectory() {
        return directory;
    }

    /**
     * @return path of the serialized state file
     */
    public Path getStateFile() {
        return stateFile;
    }

    /**
     * @return path of the flat summary file
     */
    public Path getSummaryFile() {
        return summaryFile;
    }

    @Override
    public void save(GameState state) {
        Objects.requireNonNull(state, "state");
        state.markSaved(System.currentTimeMillis());
        try {
            Files.createDirectories(directory);
            writeState(state);
            Files.writeString(summaryFile, formatSummary(state), StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING,
                    StandardOpenOption.WRITE);
        } catch (IOException exception) {
            throw new PersistenceException("No se pudo guardar la partida.", exception);
        }
    }

    private void writeState(GameState state) throws IOException {
        Path temporary = directory.resolve(STATE_FILE + ".tmp");
        try (ObjectOutputStream output = new ObjectOutputStream(
                new BufferedOutputStream(Files.newOutputStream(temporary,
                        StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING,
                        StandardOpenOption.WRITE)))) {
            output.writeObject(state);
        }
        try {
            Files.move(temporary, stateFile, StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException exception) {
            Files.move(temporary, stateFile, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    @Override
    public Optional<GameState> load() {
        if (!Files.isRegularFile(stateFile)) {
            return Optional.empty();
        }
        try (ObjectInputStream input = new ObjectInputStream(
                new BufferedInputStream(Files.newInputStream(stateFile)))) {
            Object read = input.readObject();
            if (!(read instanceof GameState state)) {
                throw new PersistenceException(
                        "El archivo de guardado no contiene una partida válida.");
            }
            if (state.getVersion() != GameState.CURRENT_VERSION) {
                throw new PersistenceException(
                        "La partida guardada pertenece a una versión anterior del juego.");
            }
            return Optional.of(state);
        } catch (IOException | ClassNotFoundException exception) {
            throw new PersistenceException("No se pudo leer la partida guardada.", exception);
        }
    }

    @Override
    public Optional<SaveSummary> summary() {
        if (!Files.isRegularFile(stateFile)) {
            return Optional.empty();
        }
        return load().map(SaveSummary::from);
    }

    @Override
    public boolean exists() {
        return Files.isRegularFile(stateFile);
    }

    @Override
    public void clear() {
        try {
            Files.deleteIfExists(stateFile);
            Files.deleteIfExists(summaryFile);
            Files.deleteIfExists(directory.resolve(STATE_FILE + ".tmp"));
        } catch (IOException exception) {
            throw new PersistenceException("No se pudo borrar la partida guardada.", exception);
        }
    }

    /**
     * Builds the flat summary written next to the serialized state.
     *
     * @param state state to describe
     * @return text content of {@code partida.txt}
     */
    static String formatSummary(GameState state) {
        return "jugador=" + state.getHumanPlayer().getNickname() + System.lineSeparator()
                + "estado=" + state.getStatus().name() + System.lineSeparator()
                + "hundidos_jugador=" + state.getHumanPlayer().getShipsSunk() + System.lineSeparator()
                + "hundidos_maquina=" + state.getMachinePlayer().getShipsSunk() + System.lineSeparator()
                + "hundidos_totales=" + SaveSummary.from(state).totalSunkShips() + System.lineSeparator()
                + "disparos=" + state.getHistory().size() + System.lineSeparator()
                + "guardado=" + Instant.ofEpochMilli(state.getLastSavedAt()) + System.lineSeparator();
    }
}
