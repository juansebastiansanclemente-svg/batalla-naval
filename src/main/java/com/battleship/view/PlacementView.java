package com.battleship.view;

import com.battleship.controller.GameController;
import com.battleship.model.Board;
import com.battleship.model.Coordinate;
import com.battleship.model.InvalidPlacementException;
import com.battleship.model.Orientation;
import com.battleship.model.ShipType;
import java.io.IOException;
import java.util.EnumMap;
import java.util.Map;
import javafx.animation.FadeTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Bounds;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Tooltip;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.DragEvent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/**
 * Screen used to place the human fleet before the battle starts.
 *
 * <p>The board is interactive: selecting a ship and clicking a cell places it,
 * and the fleet cards can also be dragged onto the board. A live preview in
 * green or red shows whether the candidate position is valid. The screen
 * exposes the orientation controls, the random placement helper and the button
 * that starts the battle.</p>
 *
 * <p>The layout is declared in {@code placement-view.fxml} for editing with
 * Scene Builder; the board and the draggable fleet cards are reusable JavaFX
 * components added to the FXML containers.</p>
 *
 * @author Batalla Naval team
 */
public final class PlacementView extends BorderPane {

    private final GameController controller;
    private final MainView mainView;
    private final BoardView boardView = new BoardView(true, true);
    private final BoardPanel boardPanel = new BoardPanel(
            "Tu tablero de posición",
            "Arrastra un barco o selecciónalo y haz clic en una casilla. Clic sobre un barco para retirarlo.",
            boardView, true);
    private final Map<ShipType, FleetCard> fleetCards = new EnumMap<>(ShipType.class);

    @FXML
    private Button backButton;
    @FXML
    private Label nicknameLabel;
    @FXML
    private Button previewButton;
    @FXML
    private VBox boardContainer;
    @FXML
    private ProgressBar progressBar;
    @FXML
    private Label progressLabel;
    @FXML
    private VBox fleetCardsBox;
    @FXML
    private ToggleButton horizontalButton;
    @FXML
    private ToggleButton verticalButton;
    @FXML
    private Button undoButton;
    @FXML
    private Button clearButton;
    @FXML
    private Button randomButton;
    @FXML
    private Label statusLabel;
    @FXML
    private Button startButton;

    private ShipType selectedType;
    private Orientation orientation = Orientation.HORIZONTAL;
    private boolean draggingShip;
    private Coordinate dragPreviewCoordinate;

    /**
     * Creates the placement screen.
     *
     * @param controller game controller
     * @param mainView   navigation coordinator
     */
    public PlacementView(GameController controller, MainView mainView) {
        this.controller = controller;
        this.mainView = mainView;
        getStyleClass().add("screen");
        loadFxml();

        boardContainer.getChildren().add(boardPanel);
        boardPanel.setMaxHeight(Double.MAX_VALUE);
        nicknameLabel.setText("Jugador: " + controller.getNickname());

        backButton.setOnAction(event -> leavePlacement());
        previewButton.setTooltip(new Tooltip(
                "Disponible solo antes de comenzar la partida (HU-3)."));
        previewButton.setOnAction(event -> showOpponentPreview());

        ToggleGroup orientationGroup = new ToggleGroup();
        horizontalButton.setToggleGroup(orientationGroup);
        verticalButton.setToggleGroup(orientationGroup);
        horizontalButton.setSelected(true);
        horizontalButton.setOnAction(event -> setOrientation(Orientation.HORIZONTAL));
        verticalButton.setOnAction(event -> setOrientation(Orientation.VERTICAL));

        randomButton.setOnAction(event -> {
            controller.randomizeHumanFleet();
            selectedType = null;
            refresh();
        });
        undoButton.setOnAction(event -> {
            controller.removeLastHumanShip();
            selectFirstAvailable();
            refresh();
        });
        clearButton.setOnAction(event -> {
            controller.clearHumanFleet();
            selectFirstAvailable();
            refresh();
        });
        startButton.setOnAction(event -> startBattle());

        populateFleetCards();
        boardView.setOnCellClicked(this::handleBoardClick);
        boardView.setOnCellHovered(this::handleHover);
        boardView.setOnDragOver(this::handleDragOver);
        boardView.setOnDragDropped(this::handleDragDropped);
        boardView.setOnDragExited(this::handleDragExited);
        setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.R) {
                toggleOrientation();
            }
        });

        selectFirstAvailable();
        refresh();

        FadeTransition fade = new FadeTransition(Duration.millis(350), boardPanel);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();
    }

    private void loadFxml() {
        FXMLLoader loader = new FXMLLoader(PlacementView.class.getResource("placement-view.fxml"));
        loader.setRoot(this);
        loader.setController(this);
        try {
            loader.load();
        } catch (IOException exception) {
            throw new IllegalStateException("No se pudo cargar placement-view.fxml", exception);
        }
    }

    private void populateFleetCards() {
        for (ShipType type : ShipType.values()) {
            FleetCard card = new FleetCard(type);
            card.setOnMouseClicked(event -> selectType(type));
            card.setOnDragDetected(event -> startShipDrag(card, type, event));
            card.setOnDragDone(event -> finishShipDrag(card));
            fleetCards.put(type, card);
            fleetCardsBox.getChildren().add(card);
        }
    }

    private void selectType(ShipType type) {
        int remaining = controller.getRemainingFleet().getOrDefault(type, 0);
        if (remaining <= 0) {
            setStatus("Ya colocaste todos los barcos de este tipo. Clic sobre uno para retirarlo.",
                    "warn");
            return;
        }
        selectedType = type;
        boardView.clearPlacementPreview();
        refreshCards();
        setStatus(type.getDisplayName()
                + " seleccionado. Arrástralo o elige la casilla inicial.", "info");
    }

    private void selectFirstAvailable() {
        for (ShipType type : ShipType.values()) {
            if (controller.getRemainingFleet().getOrDefault(type, 0) > 0) {
                selectedType = type;
                refreshCards();
                return;
            }
        }
        selectedType = null;
        refreshCards();
    }

    private void setOrientation(Orientation newOrientation) {
        orientation = newOrientation;
        boardView.clearPlacementPreview();
        setStatus("Orientación " + orientation.getDisplayName().toLowerCase() + ".", "info");
    }

    private void toggleOrientation() {
        setOrientation(orientation.toggle());
    }

    private void handleBoardClick(Coordinate coordinate) {
        boolean hasSelection = selectedType != null
                && controller.getRemainingFleet().getOrDefault(selectedType, 0) > 0;
        if (hasSelection) {
            try {
                controller.placeHumanShip(selectedType, coordinate, orientation);
                setStatus("Barco colocado en " + coordinate.toNotation() + ".", "ok");
                if (controller.getRemainingFleet().getOrDefault(selectedType, 0) == 0) {
                    selectFirstAvailable();
                }
            } catch (InvalidPlacementException exception) {
                setStatus(exception.getMessage() + ". Prueba otra casilla.", "error");
            }
        } else if (controller.removeHumanShipAt(coordinate)) {
            setStatus("Barco retirado de " + coordinate.toNotation() + ".", "info");
            selectFirstAvailable();
        } else {
            setStatus("Selecciona un tipo de barco en el panel derecho.", "warn");
        }
        refresh();
    }

    private void handleHover(Coordinate coordinate) {
        if (draggingShip) {
            return;
        }
        if (coordinate == null || selectedType == null
                || controller.getRemainingFleet().getOrDefault(selectedType, 0) <= 0) {
            boardView.clearPlacementPreview();
            return;
        }
        boardView.setPlacementPreview(selectedType, coordinate, orientation);
    }

    private void startShipDrag(FleetCard card, ShipType type, MouseEvent event) {
        if (controller.getRemainingFleet().getOrDefault(type, 0) <= 0) {
            setStatus("Ya colocaste todos los barcos de este tipo. Clic sobre uno para retirarlo.",
                    "warn");
            event.consume();
            return;
        }
        selectedType = type;
        draggingShip = true;
        card.setOpacity(0.55);
        clearDragPreview();
        refreshCards();
        Dragboard dragboard = card.startDragAndDrop(TransferMode.COPY);
        ClipboardContent content = new ClipboardContent();
        content.put(FleetCard.SHIP_TYPE_FORMAT, type);
        dragboard.setContent(content);
        event.consume();
    }

    private void finishShipDrag(FleetCard card) {
        draggingShip = false;
        card.setOpacity(1);
        clearDragPreview();
    }

    private void handleDragOver(DragEvent event) {
        ShipType type = draggedShipType(event.getDragboard());
        if (type == null) {
            return;
        }
        Coordinate coordinate = boardView.getCoordinateAt(event.getSceneX(), event.getSceneY());
        if (coordinate == null) {
            clearDragPreview();
            return;
        }
        event.acceptTransferModes(TransferMode.COPY);
        if (!coordinate.equals(dragPreviewCoordinate)) {
            dragPreviewCoordinate = coordinate;
            boardView.setPlacementPreview(type, coordinate, orientation);
        }
        event.consume();
    }

    private void handleDragExited(DragEvent event) {
        Bounds bounds = boardView.localToScene(boardView.getBoundsInLocal());
        if (!bounds.contains(event.getSceneX(), event.getSceneY())) {
            clearDragPreview();
        }
    }

    private void handleDragDropped(DragEvent event) {
        ShipType type = draggedShipType(event.getDragboard());
        Coordinate coordinate = boardView.getCoordinateAt(event.getSceneX(), event.getSceneY());
        boolean success = false;
        if (type != null && coordinate != null) {
            try {
                controller.placeHumanShip(type, coordinate, orientation);
                setStatus(type.getDisplayName() + " colocado en " + coordinate.toNotation() + ".",
                        "ok");
                selectedType = type;
                if (controller.getRemainingFleet().getOrDefault(type, 0) == 0) {
                    selectFirstAvailable();
                }
                success = true;
            } catch (InvalidPlacementException exception) {
                setStatus(exception.getMessage() + ". Prueba otra casilla.", "error");
            }
        } else if (type != null) {
            setStatus("Suelta el barco sobre una casilla del tablero.", "warn");
        }
        draggingShip = false;
        clearDragPreview();
        refresh();
        event.setDropCompleted(success);
        event.consume();
    }

    private ShipType draggedShipType(Dragboard dragboard) {
        if (dragboard == null || !dragboard.hasContent(FleetCard.SHIP_TYPE_FORMAT)) {
            return null;
        }
        Object content = dragboard.getContent(FleetCard.SHIP_TYPE_FORMAT);
        return content instanceof ShipType ? (ShipType) content : null;
    }

    private void clearDragPreview() {
        dragPreviewCoordinate = null;
        boardView.clearPlacementPreview();
    }

    /**
     * Opens the HU-3 verification dialog with the machine fleet.
     */
    private void showOpponentPreview() {
        try {
            Board machineBoard = controller.previewMachineBoard();
            OpponentPreviewDialog dialog = new OpponentPreviewDialog(
                    getScene() == null ? null : getScene().getWindow(), machineBoard);
            dialog.showAndWait();
        } catch (IllegalStateException exception) {
            setStatus(exception.getMessage(), "warn");
        }
    }

    private void startBattle() {
        if (!controller.startBattle()) {
            setStatus("Faltan barcos por colocar: " + missingShips() + ".", "warn");
            return;
        }
        mainView.showGame();
    }

    private long missingShips() {
        long placed = controller.getHumanBoard().getShips().size();
        return ShipType.totalShips() - placed;
    }

    private void leavePlacement() {
        boolean hasShips = controller.getHumanBoard() != null
                && !controller.getHumanBoard().getShips().isEmpty();
        if (hasShips && !Alerts.confirm("Abandonar colocación",
                "¿Volver al menú?",
                "Perderás la flota que has colocado hasta ahora.")) {
            return;
        }
        mainView.showStart();
    }

    /**
     * Refreshes the board, progress, fleet cards and action states.
     */
    public void refresh() {
        boardView.setBoard(controller.getHumanBoard());
        boardView.clearPlacementPreview();
        int placed = controller.getHumanBoard() == null ? 0 : controller.getHumanBoard().getShips().size();
        progressBar.setProgress((double) placed / ShipType.totalShips());
        progressLabel.setText(placed + " de " + ShipType.totalShips() + " barcos colocados");
        boardPanel.setBadge(placed + "/" + ShipType.totalShips());
        refreshCards();
        startButton.setDisable(!controller.canStartBattle());
        if (controller.isHumanFleetComplete()) {
            setStatus("Flota completa. ¡Puedes comenzar la batalla!", "ok");
        } else if (statusLabel.getText() == null || statusLabel.getText().isEmpty()) {
            setStatus("Arrastra un barco al tablero o selecciónalo y haz clic en una casilla.",
                    "info");
        }
    }

    private void refreshCards() {
        for (ShipType type : ShipType.values()) {
            int remaining = controller.getRemainingFleet().getOrDefault(type, 0);
            fleetCards.get(type).update(remaining, type.getQuantity(), type == selectedType);
        }
    }

    private void setStatus(String message, String tone) {
        statusLabel.setText(message);
        statusLabel.getStyleClass().removeAll("status-ok", "status-warn", "status-error", "status-info");
        statusLabel.getStyleClass().add("status-" + tone);
    }
}
