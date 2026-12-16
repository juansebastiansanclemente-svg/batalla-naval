package com.battleship.view;

import com.battleship.controller.GameController;
import com.battleship.model.Board;
import com.battleship.model.Coordinate;
import com.battleship.model.InvalidPlacementException;
import com.battleship.model.Orientation;
import com.battleship.model.ShipType;
import java.util.EnumMap;
import java.util.Map;
import javafx.animation.FadeTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Tooltip;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/**
 * Screen used to place the human fleet before the battle starts.
 *
 * <p>The board is interactive: selecting a ship and clicking a cell places it.
 * A live preview in green or red shows whether the candidate position is valid.
 * The same screen exposes the orientation controls, the random placement helper
 * and the button that starts the battle.</p>
 *
 * @author Batalla Naval team
 */
public final class PlacementView extends BorderPane {

    private final GameController controller;
    private final MainView mainView;
    private final BoardView boardView = new BoardView(true, true);
    private final BoardPanel boardPanel = new BoardPanel(
            "Tu tablero de posición",
            "Selecciona un barco y haz clic en una casilla. Clic sobre un barco para retirarlo.",
            boardView, true);
    private final Map<ShipType, FleetCard> fleetCards = new EnumMap<>(ShipType.class);
    private final Label statusLabel = new Label();
    private final ProgressBar progressBar = new ProgressBar(0);
    private final Label progressLabel = new Label();
    private final Button startButton = new Button("Comenzar batalla");
    private final Button previewButton = new Button("Ver tablero enemigo");
    private ShipType selectedType;
    private Orientation orientation = Orientation.HORIZONTAL;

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
        setTop(buildHeader());
        setCenter(buildContent());
        setPadding(new Insets(18, 28, 24, 28));

        boardView.setOnCellClicked(this::handleBoardClick);
        boardView.setOnCellHovered(this::handleHover);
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

    private HBox buildHeader() {
        Button back = new Button("← Menú");
        back.getStyleClass().addAll("button", "button-ghost");
        back.setOnAction(event -> leavePlacement());

        VBox titles = new VBox(2,
                new Label("Despliega tu flota"),
                styledLabel("Jugador: " + controller.getNickname(), "header-subtitle"));
        ((Label) titles.getChildren().get(0)).getStyleClass().add("screen-title");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        previewButton.getStyleClass().addAll("button", "button-secondary");
        previewButton.setTooltip(new Tooltip(
                "Disponible solo antes de comenzar la partida (HU-3)."));
        previewButton.setOnAction(event -> showOpponentPreview());

        Label step = new Label("PASO 1 DE 2");
        step.getStyleClass().addAll("pill", "pill-accent");
        HBox header = new HBox(16, back, titles, spacer, previewButton, step);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().add("screen-header");
        header.setPadding(new Insets(0, 0, 14, 0));
        return header;
    }

    private Label styledLabel(String text, String styleClass) {
        Label label = new Label(text);
        label.getStyleClass().add(styleClass);
        return label;
    }

    private HBox buildContent() {
        boardPanel.setMaxHeight(Double.MAX_VALUE);
        HBox content = new HBox(22, boardPanel, buildSidebar());
        content.setAlignment(Pos.TOP_CENTER);
        HBox.setHgrow(boardPanel, Priority.ALWAYS);
        return content;
    }

    private VBox buildSidebar() {
        VBox fleetCardsBox = new VBox(8);
        for (ShipType type : ShipType.values()) {
            FleetCard card = new FleetCard(type);
            card.setOnMouseClicked(event -> selectType(type));
            fleetCards.put(type, card);
            fleetCardsBox.getChildren().add(card);
        }

        ToggleGroup group = new ToggleGroup();
        ToggleButton horizontal = new ToggleButton("Horizontal");
        ToggleButton vertical = new ToggleButton("Vertical");
        horizontal.setToggleGroup(group);
        vertical.setToggleGroup(group);
        horizontal.setSelected(true);
        for (ToggleButton button : new ToggleButton[]{horizontal, vertical}) {
            button.getStyleClass().add("toggle-chip");
            button.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(button, Priority.ALWAYS);
        }
        horizontal.setOnAction(event -> setOrientation(Orientation.HORIZONTAL));
        vertical.setOnAction(event -> setOrientation(Orientation.VERTICAL));
        HBox orientationRow = new HBox(8, horizontal, vertical);

        Button random = new Button("Colocar al azar");
        random.getStyleClass().addAll("button", "button-secondary");
        random.setMaxWidth(Double.MAX_VALUE);
        random.setOnAction(event -> {
            controller.randomizeHumanFleet();
            selectedType = null;
            refresh();
        });

        Button undo = new Button("Quitar último");
        Button clear = new Button("Limpiar");
        undo.getStyleClass().addAll("button", "button-ghost");
        clear.getStyleClass().addAll("button", "button-ghost");
        undo.setMaxWidth(Double.MAX_VALUE);
        clear.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(undo, Priority.ALWAYS);
        HBox.setHgrow(clear, Priority.ALWAYS);
        undo.setOnAction(event -> {
            controller.removeLastHumanShip();
            selectFirstAvailable();
            refresh();
        });
        clear.setOnAction(event -> {
            controller.clearHumanFleet();
            selectFirstAvailable();
            refresh();
        });

        progressBar.setMaxWidth(Double.MAX_VALUE);
        progressBar.getStyleClass().add("fleet-progress");
        progressLabel.getStyleClass().add("muted-label");

        startButton.getStyleClass().addAll("button", "button-primary", "button-wide");
        startButton.setMaxWidth(Double.MAX_VALUE);
        startButton.setOnAction(event -> startBattle());

        statusLabel.getStyleClass().add("status-line");
        statusLabel.setWrapText(true);

        VBox sidebar = new VBox(14,
                styledLabel("TU FLOTA", "section-label"),
                progressBar,
                progressLabel,
                fleetCardsBox,
                styledLabel("ORIENTACIÓN", "section-label"),
                orientationRow,
                new HBox(8, undo, clear),
                random,
                statusLabel,
                startButton);
        sidebar.getStyleClass().add("side-panel");
        sidebar.setPadding(new Insets(18));
        sidebar.setPrefWidth(330);
        sidebar.setMinWidth(300);
        return sidebar;
    }

    private void selectType(ShipType type) {
        int remaining = controller.getRemainingFleet().getOrDefault(type, 0);
        if (remaining <= 0) {
            setStatus("Ya colocaste todos los barcos de este tipo. Clic sobre uno para retirarlo.", "warn");
            return;
        }
        selectedType = type;
        boardView.clearPlacementPreview();
        refreshCards();
        setStatus(type.getDisplayName() + " seleccionado. Elige la casilla inicial.", "info");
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
        if (coordinate == null || selectedType == null
                || controller.getRemainingFleet().getOrDefault(selectedType, 0) <= 0) {
            boardView.clearPlacementPreview();
            return;
        }
        boardView.setPlacementPreview(selectedType, coordinate, orientation);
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
            setStatus("Selecciona un barco y haz clic en el tablero.", "info");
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
