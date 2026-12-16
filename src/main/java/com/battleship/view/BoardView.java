package com.battleship.view;

import com.battleship.model.Board;
import com.battleship.model.CellState;
import com.battleship.model.Coordinate;
import com.battleship.model.Orientation;
import com.battleship.model.Ship;
import com.battleship.model.ShipType;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import javafx.geometry.Bounds;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Line;
import javafx.scene.shape.StrokeLineCap;

/**
 * Interactive JavaFX board.
 *
 * <p>Renders a ten by ten grid with coordinate labels. The same component is
 * used for the human territory, the enemy territory and the verification
 * preview of the machine fleet.</p>
 *
 * <p>When ships are hidden, a hit only draws the explosion marker: revealing
 * the hull would disclose the ship orientation before it is sunk. The complete
 * hull is drawn again once the ship reaches the {@link CellState#SUNK} state.</p>
 *
 * @author Batalla Naval team
 */
public final class BoardView extends StackPane {

    /** Default size of each individual cell in pixels. */
    public static final double CELL_SIZE = 34;

    private final double cellSize;
    private final GridPane grid = new GridPane();
    private final CellView[][] cellViews = new CellView[Board.SIZE][Board.SIZE];
    private Board board;
    private boolean revealShips;
    private boolean interactive;
    private Consumer<Coordinate> onCellClicked;
    private Consumer<Coordinate> onCellHovered;
    private ShipType previewType;
    private Coordinate previewOrigin;
    private Orientation previewOrientation = Orientation.HORIZONTAL;

    /**
     * Creates a board view.
     *
     * @param revealShips whether intact ships should be visible
     * @param interactive whether cells react to the mouse
     */
    public BoardView(boolean revealShips, boolean interactive) {
        this(revealShips, interactive, CELL_SIZE);
    }

    /**
     * Creates a board view with a custom cell size.
     *
     * <p>A smaller cell size is useful for compact contexts such as the HU-3
     * verification dialog.</p>
     *
     * @param revealShips whether intact ships should be visible
     * @param interactive whether cells react to the mouse
     * @param cellSize    side of every cell in pixels
     */
    public BoardView(boolean revealShips, boolean interactive, double cellSize) {
        this.revealShips = revealShips;
        this.interactive = interactive;
        this.cellSize = cellSize;
        getStyleClass().add("board-view");
        grid.getStyleClass().add("board-grid");
        grid.setHgap(2);
        grid.setVgap(2);
        grid.setPadding(new Insets(8));
        grid.setAlignment(Pos.CENTER);
        grid.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        setMinSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        getChildren().add(grid);
        buildGrid();
    }

    private void buildGrid() {
        for (int column = 0; column < Board.SIZE; column++) {
            String label = String.valueOf((char) ('A' + column));
            grid.add(createLabel(label, "board-label-column"), column + 1, 0);
        }
        for (int row = 0; row < Board.SIZE; row++) {
            grid.add(createLabel(String.valueOf(row + 1), "board-label-row"), 0, row + 1);
            for (int column = 0; column < Board.SIZE; column++) {
                Coordinate coordinate = new Coordinate(row, column);
                CellView cellView = new CellView(coordinate);
                cellViews[row][column] = cellView;
                grid.add(cellView, column + 1, row + 1);
            }
        }
    }

    private javafx.scene.control.Label createLabel(String text, String styleClass) {
        javafx.scene.control.Label label = new javafx.scene.control.Label(text);
        label.getStyleClass().addAll("board-label", styleClass);
        label.setPrefSize(cellSize, cellSize);
        label.setAlignment(Pos.CENTER);
        GridPane.setHalignment(label, HPos.CENTER);
        return label;
    }

    /**
     * Sets the board that will be rendered.
     *
     * @param board board to show
     */
    public void setBoard(Board board) {
        this.board = board;
        refresh();
    }

    /**
     * @return board currently rendered
     */
    public Board getBoard() {
        return board;
    }

    /**
     * Enables or disables ship visibility.
     *
     * @param revealShips {@code true} to show intact ships
     */
    public void setRevealShips(boolean revealShips) {
        this.revealShips = revealShips;
        refresh();
    }

    /**
     * Enables or disables mouse interaction.
     *
     * @param interactive {@code true} to receive clicks
     */
    public void setInteractive(boolean interactive) {
        this.interactive = interactive;
        refresh();
    }

    /**
     * Registers the click callback.
     *
     * @param onCellClicked callback that receives the clicked coordinate
     */
    public void setOnCellClicked(Consumer<Coordinate> onCellClicked) {
        this.onCellClicked = onCellClicked;
    }

    /**
     * Registers the hover callback. The callback receives {@code null} when the
     * mouse leaves the board.
     *
     * @param onCellHovered hover callback
     */
    public void setOnCellHovered(Consumer<Coordinate> onCellHovered) {
        this.onCellHovered = onCellHovered;
    }

    /**
     * Shows a placement preview under the mouse.
     *
     * @param type        ship being placed
     * @param origin      candidate origin
     * @param orientation candidate orientation
     */
    public void setPlacementPreview(ShipType type, Coordinate origin, Orientation orientation) {
        this.previewType = type;
        this.previewOrigin = origin;
        this.previewOrientation = orientation == null ? Orientation.HORIZONTAL : orientation;
        refresh();
    }

    /**
     * Clears the placement preview.
     */
    public void clearPlacementPreview() {
        setPlacementPreview(null, null, Orientation.HORIZONTAL);
    }

    /**
     * Finds the board cell located under a point in scene coordinates.
     *
     * <p>Drag and drop handlers use this method to translate the mouse position
     * into a board coordinate while a ship is dragged over the board.</p>
     *
     * @param sceneX horizontal coordinate in the scene
     * @param sceneY vertical coordinate in the scene
     * @return coordinate under the point, or {@code null} when the point is not
     *         over a board cell
     */
    public Coordinate getCoordinateAt(double sceneX, double sceneY) {
        for (int row = 0; row < Board.SIZE; row++) {
            for (int column = 0; column < Board.SIZE; column++) {
                CellView cell = cellViews[row][column];
                Bounds bounds = cell.localToScene(cell.getBoundsInLocal());
                if (bounds.contains(sceneX, sceneY)) {
                    return new Coordinate(row, column);
                }
            }
        }
        return null;
    }

    /**
     * Redraws every cell from the current board state.
     */
    public void refresh() {
        Preview preview = calculatePreview();
        for (int row = 0; row < Board.SIZE; row++) {
            for (int column = 0; column < Board.SIZE; column++) {
                Coordinate coordinate = new Coordinate(row, column);
                CellState state = board == null ? CellState.EMPTY : board.getCellState(coordinate);
                Ship ship = board == null
                        ? null
                        : board.getShipAt(coordinate).orElse(null);
                boolean previewOk = preview.valid && preview.cells.contains(coordinate);
                boolean previewBad = !preview.valid && preview.cells.contains(coordinate);
                cellViews[row][column].update(state, ship, revealShips, interactive,
                        previewOk, previewBad);
            }
        }
    }

    private Preview calculatePreview() {
        if (board == null || previewType == null || previewOrigin == null) {
            return new Preview(Set.of(), false);
        }
        Set<Coordinate> cells = new HashSet<>();
        boolean valid = true;
        for (int index = 0; index < previewType.getSize(); index++) {
            int row = previewOrigin.getRow() + (previewOrientation == Orientation.VERTICAL ? index : 0);
            int column = previewOrigin.getColumn() + (previewOrientation == Orientation.HORIZONTAL ? index : 0);
            if (row >= Board.SIZE || column >= Board.SIZE) {
                valid = false;
                continue;
            }
            Coordinate coordinate = new Coordinate(row, column);
            cells.add(coordinate);
            if (board.getCellState(coordinate) != CellState.EMPTY) {
                valid = false;
            }
        }
        return new Preview(cells, valid);
    }

    private static final class Preview {
        private final Set<Coordinate> cells;
        private final boolean valid;

        private Preview(Set<Coordinate> cells, boolean valid) {
            this.cells = cells;
            this.valid = valid;
        }
    }

    /**
     * One cell of the board.
     */
    private final class CellView extends StackPane {

        private final Coordinate coordinate;
        private final Tooltip tooltip;

        private CellView(Coordinate coordinate) {
            this.coordinate = coordinate;
            this.tooltip = new Tooltip(coordinate.toNotation());
            Tooltip.install(this, tooltip);
            setPrefSize(cellSize, cellSize);
            setMinSize(cellSize, cellSize);
            setMaxSize(cellSize, cellSize);
            getStyleClass().add("cell");
            setOnMouseClicked(event -> {
                if (interactive && onCellClicked != null) {
                    onCellClicked.accept(coordinate);
                }
            });
            setOnMouseEntered(event -> {
                if (interactive && onCellHovered != null) {
                    onCellHovered.accept(coordinate);
                }
            });
            setOnMouseExited(event -> {
                if (interactive && onCellHovered != null) {
                    onCellHovered.accept(null);
                }
            });
        }

        private void update(CellState state, Ship ship, boolean reveal,
                            boolean clickable, boolean previewOk, boolean previewBad) {
            getStyleClass().setAll("cell");
            getChildren().clear();

            boolean showShip = ship != null && (reveal || state == CellState.SUNK);
            String stateClass;
            if (state == CellState.MISS) {
                stateClass = "cell-miss";
                addMissMark();
            } else if (state == CellState.HIT) {
                stateClass = "cell-hit";
            } else if (state == CellState.SUNK) {
                stateClass = "cell-sunk";
            } else if (showShip) {
                stateClass = "cell-ship";
            } else {
                stateClass = "cell-empty";
            }
            getStyleClass().add(stateClass);

            if (showShip) {
                getChildren().add(ShipFigure.create(ship, coordinate, state, cellSize));
            } else if (state == CellState.HIT) {
                getChildren().add(ShipFigure.createHitMarker(cellSize));
            }
            if (previewOk) {
                getStyleClass().add("cell-preview-ok");
            }
            if (previewBad) {
                getStyleClass().add("cell-preview-bad");
            }
            if (clickable) {
                getStyleClass().add("cell-clickable");
            }
            tooltip.setText(tooltipText(state, ship, reveal));
        }

        private void addMissMark() {
            double inset = cellSize * 0.26;
            Line first = new Line(inset, inset, cellSize - inset, cellSize - inset);
            Line second = new Line(cellSize - inset, inset, inset, cellSize - inset);
            for (Line line : new Line[]{first, second}) {
                line.setStroke(ViewPalette.MISS);
                line.setStrokeWidth(2.2);
                line.setStrokeLineCap(StrokeLineCap.ROUND);
                line.setOpacity(0.9);
                getChildren().add(line);
            }
        }

        private String tooltipText(CellState state, Ship ship, boolean reveal) {
            String coordinateText = coordinate.toNotation();
            if (state == CellState.MISS) {
                return coordinateText + " · Agua";
            }
            if (state == CellState.HIT) {
                return coordinateText + " · Tocado";
            }
            if (state == CellState.SUNK) {
                return coordinateText + " · Hundido";
            }
            if (ship != null && reveal) {
                return coordinateText + " · " + ship.getType().getDisplayName();
            }
            return coordinateText + " · Sin disparar";
        }
    }

    /**
     * Builds a read-only copy of the preview cells for documentation and tests.
     *
     * @return list of preview cells
     */
    public List<Coordinate> getPreviewCells() {
        return board == null || previewOrigin == null
                ? List.of()
                : new ArrayList<>(calculatePreview().cells);
    }
}
