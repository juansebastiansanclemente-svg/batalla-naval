package com.battleship.view;

import com.battleship.controller.GameController;
import com.battleship.controller.GameListener;
import com.battleship.controller.MessageTone;
import com.battleship.model.Coordinate;
import com.battleship.model.GameState;
import com.battleship.model.GameStatus;
import com.battleship.model.ShotOutcome;
import com.battleship.model.ShotRecord;
import com.battleship.model.Turn;
import java.io.IOException;
import java.util.ArrayList;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.Tooltip;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Window;
import javafx.util.Duration;

/**
 * Main game screen with the two boards, the turn indicator and the battle log.
 *
 * <p>The machine plays automatically after a short pause when it is its turn.
 * The view only asks the controller to perform one shot at a time, so every
 * machine shot follows exactly the same rules as a human shot.</p>
 *
 * <p>The header offers an <strong>Ayuda</strong> button and the {@code F1} key
 * opens the same rules dialog through a scene accelerator, so the help is
 * available regardless of which control currently owns the focus.</p>
 *
 * <p>The static layout is declared in {@code game-view.fxml} for editing with
 * Scene Builder; the boards and the board panels are reusable JavaFX
 * components inserted into the FXML containers.</p>
 *
 * @author Batalla Naval team
 */
public final class GameView extends StackPane {

    private static final KeyCodeCombination HELP_SHORTCUT = new KeyCodeCombination(KeyCode.F1);

    private final GameController controller;
    private final MainView mainView;
    private final BoardView humanBoardView = new BoardView(true, false);
    private final BoardView machineBoardView = new BoardView(false, true);
    private final BoardPanel humanPanel = new BoardPanel(
            "Tu territorio", "Tus barcos y los disparos que recibe tu flota.", humanBoardView, true);
    private final BoardPanel machinePanel = new BoardPanel(
            "Territorio enemigo", "Haz clic en una casilla para disparar.", machineBoardView, false);

    @FXML
    private BorderPane contentPane;
    @FXML
    private Label sessionLabel;
    @FXML
    private Label turnLabel;
    @FXML
    private Label turnTitle;
    @FXML
    private Label turnHint;
    @FXML
    private Label playerSunkValue;
    @FXML
    private Label machineSunkValue;
    @FXML
    private Label enemyProgressLabel;
    @FXML
    private Label humanProgressLabel;
    @FXML
    private ProgressBar enemyProgress;
    @FXML
    private ProgressBar humanProgress;
    @FXML
    private ListView<ShotRecord> logList;
    @FXML
    private Label messageLabel;
    @FXML
    private Button helpButton;
    @FXML
    private Button menuButton;
    @FXML
    private VBox humanBoardContainer;
    @FXML
    private VBox machineBoardContainer;

    private final GameListener listener;
    private boolean gameOverShown;
    private boolean disposed;
    private boolean helpOpen;
    private Scene shortcutScene;
    private PauseTransition machineDelay;

    /**
     * Creates the game screen.
     *
     * @param controller game controller
     * @param mainView   navigation coordinator
     */
    public GameView(GameController controller, MainView mainView) {
        this.controller = controller;
        this.mainView = mainView;
        getStyleClass().add("screen");
        loadFxml();

        contentPane.setMinSize(0, 0);
        contentPane.setPadding(new Insets(14, 22, 8, 22));
        contentPane.prefWidthProperty().bind(widthProperty());
        contentPane.prefHeightProperty().bind(heightProperty());

        humanPanel.setMaxWidth(Double.MAX_VALUE);
        machinePanel.setMaxWidth(Double.MAX_VALUE);
        humanBoardContainer.getChildren().add(humanPanel);
        machineBoardContainer.getChildren().add(machinePanel);
        sessionLabel.setText("Sesión de " + controller.getNickname());
        helpButton.setTooltip(new Tooltip("Consultar las reglas de la batalla (F1)"));
        helpButton.setOnAction(event -> showHelp());
        menuButton.setOnAction(event -> leaveGame());
        logList.setCellFactory(list -> new BattleLogCell());
        logList.setPlaceholder(new Label("Todavía no hay disparos."));

        machineBoardView.setOnCellClicked(this::fireAtEnemy);
        listener = new GameListener() {
            @Override
            public void onStateChanged(GameState state) {
                updateView(state);
            }

            @Override
            public void onMessage(String message, MessageTone tone) {
                showMessage(message, tone);
            }

            @Override
            public void onGameFinished(GameState state) {
                Platform.runLater(() -> showGameOver(state));
            }
        };
        controller.addListener(listener);
        updateView(controller.getState());
        sceneProperty().addListener((observable, oldScene, newScene) ->
                installHelpShortcut(newScene));

        FadeTransition fade = new FadeTransition(Duration.millis(350), contentPane);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();
    }

    private void loadFxml() {
        FXMLLoader loader = new FXMLLoader(GameView.class.getResource("game-view.fxml"));
        loader.setRoot(this);
        loader.setController(this);
        try {
            loader.load();
        } catch (IOException exception) {
            throw new IllegalStateException("No se pudo cargar game-view.fxml", exception);
        }
    }

    private void fireAtEnemy(Coordinate coordinate) {
        if (!controller.canHumanFire()) {
            showMessage("Espera el turno de la máquina.", MessageTone.WARNING);
            return;
        }
        controller.fireAt(coordinate);
    }

    private void updateView(GameState state) {
        if (state == null || disposed) {
            return;
        }
        humanBoardView.setBoard(state.getHumanBoard());
        machineBoardView.setBoard(state.getMachineBoard());
        machineBoardView.setInteractive(state.getStatus().isInProgress()
                && state.getCurrentTurn() == Turn.HUMAN);

        playerSunkValue.setText(String.valueOf(state.getHumanPlayer().getShipsSunk()));
        machineSunkValue.setText(String.valueOf(state.getMachinePlayer().getShipsSunk()));

        long enemySunk = state.getMachineBoard().getSunkShipCount();
        long humanRemaining = state.getHumanBoard().getRemainingShipCount();
        enemyProgress.setProgress((double) enemySunk / 10.0);
        humanProgress.setProgress((double) humanRemaining / 10.0);
        enemyProgressLabel.setText(enemySunk + " / 10 hundidos");
        humanProgressLabel.setText(humanRemaining + " / 10 a flote");

        machinePanel.setBadge(enemySunk + "/10 hundidos");
        humanPanel.setBadge(humanRemaining + "/10 a flote");

        updateTurn(state);
        logList.setItems(FXCollections.observableArrayList(new ArrayList<>(state.getHistory())));
        if (!logList.getItems().isEmpty()) {
            logList.scrollTo(logList.getItems().size() - 1);
        }

        if (state.getStatus().isFinished() && !gameOverShown) {
            Platform.runLater(() -> showGameOver(state));
        } else if (state.getStatus().isInProgress() && state.getCurrentTurn() == Turn.MACHINE) {
            scheduleMachineTurn();
        }
    }

    private void updateTurn(GameState state) {
        if (state.getStatus() == GameStatus.HUMAN_WON) {
            turnLabel.setText("Victoria");
            turnLabel.getStyleClass().setAll("pill", "pill-turn-over");
            turnTitle.setText("¡Ganaste!");
            turnHint.setText("Toda la flota enemiga está hundida.");
        } else if (state.getStatus() == GameStatus.MACHINE_WON) {
            turnLabel.setText("Derrota");
            turnLabel.getStyleClass().setAll("pill", "pill-turn-over");
            turnTitle.setText("Derrota");
            turnHint.setText("La máquina hundió tu flota.");
        } else if (state.getCurrentTurn() == Turn.HUMAN) {
            turnLabel.setText("Tu turno");
            turnLabel.getStyleClass().setAll("pill", "pill-turn-human");
            turnTitle.setText("Tu turno");
            turnHint.setText("Dispara al tablero enemigo.");
        } else {
            turnLabel.setText("Máquina");
            turnLabel.getStyleClass().setAll("pill", "pill-turn-machine");
            turnTitle.setText("Turno de la máquina");
            turnHint.setText("La máquina está calculando su disparo...");
        }
    }

    private void scheduleMachineTurn() {
        if (disposed || gameOverShown || !controller.isMachineTurn()) {
            return;
        }
        if (machineDelay != null) {
            return;
        }
        PauseTransition pause = new PauseTransition(Duration.millis(750));
        machineDelay = pause;
        pause.setOnFinished(event -> {
            machineDelay = null;
            if (!disposed && !gameOverShown && controller.isMachineTurn()) {
                controller.performMachineShot();
            }
        });
        pause.play();
    }

    private void showMessage(String message, MessageTone tone) {
        messageLabel.setText(message);
        messageLabel.getStyleClass().removeAll(
                "message-info", "message-success", "message-warning", "message-danger");
        switch (tone) {
            case SUCCESS:
                messageLabel.getStyleClass().add("message-success");
                break;
            case WARNING:
                messageLabel.getStyleClass().add("message-warning");
                break;
            case DANGER:
                messageLabel.getStyleClass().add("message-danger");
                break;
            default:
                messageLabel.getStyleClass().add("message-info");
                break;
        }
    }

    private void showGameOver(GameState state) {
        if (gameOverShown) {
            return;
        }
        gameOverShown = true;
        stopMachineDelay();

        boolean won = state.getStatus() == GameStatus.HUMAN_WON;
        Label eyebrow = new Label("PARTIDA TERMINADA");
        eyebrow.getStyleClass().add("eyebrow");
        Label title = new Label(won ? "¡VICTORIA!" : "DERROTA");
        title.getStyleClass().add(won ? "game-over-title-win" : "game-over-title-lose");
        Label subtitle = new Label(won
                ? "Hundiste los diez barcos de la máquina."
                : "La máquina encontró toda tu flota. La próxima será tuya.");
        subtitle.getStyleClass().add("game-over-subtitle");
        subtitle.setWrapText(true);
        subtitle.setMaxWidth(420);

        HBox stats = new HBox(12,
                gameOverStat("Tus hundidos", String.valueOf(state.getHumanPlayer().getShipsSunk())),
                gameOverStat("Máquina", String.valueOf(state.getMachinePlayer().getShipsSunk())),
                gameOverStat("Disparos", String.valueOf(state.getHistory().size())));
        stats.setAlignment(Pos.CENTER);

        Button again = new Button("Jugar otra vez");
        again.getStyleClass().addAll("button", "button-primary");
        again.setOnAction(event -> mainView.replay(state.getHumanPlayer().getNickname()));
        Button menu = new Button("Menú principal");
        menu.getStyleClass().addAll("button", "button-ghost");
        menu.setOnAction(event -> mainView.showStart());
        HBox actions = new HBox(10, again, menu);
        actions.setAlignment(Pos.CENTER);

        VBox card = new VBox(14, eyebrow, title, subtitle, stats, actions);
        card.getStyleClass().add("game-over-card");
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(32, 40, 32, 40));
        card.setMaxWidth(520);

        StackPane overlay = new StackPane(card);
        overlay.getStyleClass().add("game-over-overlay");
        getChildren().add(overlay);
        FadeTransition fade = new FadeTransition(Duration.millis(320), overlay);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();
    }

    private VBox gameOverStat(String caption, String value) {
        Label valueLabel = new Label(value);
        valueLabel.getStyleClass().add("game-over-stat-value");
        Label captionLabel = new Label(caption);
        captionLabel.getStyleClass().add("stat-caption");
        VBox box = new VBox(2, valueLabel, captionLabel);
        box.getStyleClass().add("game-over-stat");
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(9, 16, 9, 16));
        return box;
    }

    private void leaveGame() {
        GameState state = controller.getState();
        if (state != null && state.getStatus().isInProgress()
                && !Alerts.confirm("Volver al menú", "¿Abandonar la partida?",
                "La partida queda guardada y podrás continuarla después.")) {
            return;
        }
        stopMachineDelay();
        mainView.showStart();
    }

    private void stopMachineDelay() {
        if (machineDelay != null) {
            machineDelay.stop();
            machineDelay = null;
        }
    }

    private void installHelpShortcut(Scene scene) {
        if (shortcutScene != null) {
            shortcutScene.getAccelerators().remove(HELP_SHORTCUT);
        }
        shortcutScene = scene;
        if (scene != null) {
            scene.getAccelerators().put(HELP_SHORTCUT, this::showHelp);
        }
    }

    private void showHelp() {
        if (disposed || helpOpen) {
            return;
        }
        helpOpen = true;
        try {
            Window owner = getScene() == null ? null : getScene().getWindow();
            new HelpDialog(owner).showAndWait();
        } finally {
            helpOpen = false;
        }
    }

    /**
     * Releases listeners, timers and the help shortcut when the view is removed.
     */
    public void dispose() {
        disposed = true;
        stopMachineDelay();
        installHelpShortcut(null);
        controller.removeListener(listener);
    }

    /**
     * Cell used by the battle log.
     */
    private static final class BattleLogCell extends ListCell<ShotRecord> {

        @Override
        protected void updateItem(ShotRecord record, boolean empty) {
            super.updateItem(record, empty);
            if (empty || record == null) {
                setText(null);
                setGraphic(null);
                return;
            }
            Circle dot = new Circle(4.5, colorFor(record));
            Label title = new Label((record.getShooter() == Turn.HUMAN ? "Tú" : "Máquina")
                    + " → " + record.getTarget().toNotation());
            title.getStyleClass().add("log-title");
            Label detail = new Label(record.getOutcome().getDisplayName() + " · " + record.getTimeLabel());
            detail.getStyleClass().add("log-detail");
            VBox text = new VBox(1, title, detail);
            HBox row = new HBox(9, dot, text);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(3, 2, 3, 2));
            setText(null);
            setGraphic(row);
        }

        private Color colorFor(ShotRecord record) {
            if (record.getOutcome() == ShotOutcome.MISS) {
                return ViewPalette.MISS;
            }
            if (record.getOutcome() == ShotOutcome.SUNK) {
                return ViewPalette.SUNK;
            }
            if (record.getOutcome() == ShotOutcome.HIT) {
                return ViewPalette.HIT;
            }
            return ViewPalette.SHIP;
        }
    }
}
